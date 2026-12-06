package refatool;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.Position;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.ObjectCreationExpr;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Ferramenta auxiliar do experimento.
 *
 * metodos  <raiz_fontes> <saida.tsv>
 *     Lista todos os metodos e construtores, com o caminho do conteiner e as faixas de linhas.
 *
 * integrar <original.java> <linha_inicio_alvo> <codigo_resposta.java> <saida.java> <relatorio.tsv>
 *     Substitui o metodo-alvo pelo metodo de mesma assinatura encontrado na resposta e insere,
 *     logo apos ele, os metodos novos (assinatura inexistente no conteiner original).
 *     Os demais membros da classe original sao mantidos sem alteracao, mesmo que a resposta
 *     traga versoes modificadas deles; essas ocorrencias sao registradas no relatorio.
 *     Codigo de saida 0 = integrado; 2 = falha de integracao (motivo no relatorio).
 */
public class Main {

    static JavaParser parser() {
        ParserConfiguration cfg = new ParserConfiguration();
        // Nivel 17 para que a analise sintatica aceite construcoes posteriores ao Java 8;
        // a violacao do Java 8 e detectada depois, na compilacao com release 8.
        cfg.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        return new JavaParser(cfg);
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) { System.err.println("uso: metodos|integrar ..."); System.exit(1); }
        switch (args[0]) {
            case "metodos": metodos(Paths.get(args[1]), Paths.get(args[2])); break;
            case "integrar": System.exit(integrar(Paths.get(args[1]), Integer.parseInt(args[2]),
                    Paths.get(args[3]), Paths.get(args[4]), Paths.get(args[5]))); break;
            default: System.err.println("comando desconhecido"); System.exit(1);
        }
    }

    // ------------------------------------------------------------------ utilidades

    /** Caminho de nomes dos conteineres (tipos, constantes de enum, classes anonimas). */
    static String conteiner(Node n) {
        Deque<String> partes = new ArrayDeque<>();
        Node p = n.getParentNode().orElse(null);
        while (p != null) {
            if (p instanceof TypeDeclaration) partes.addFirst(((TypeDeclaration<?>) p).getNameAsString());
            else if (p instanceof EnumConstantDeclaration) partes.addFirst(((EnumConstantDeclaration) p).getNameAsString());
            else if (p instanceof ObjectCreationExpr) partes.addFirst("anonima@" + p.getBegin().map(b -> b.line).orElse(0));
            p = p.getParentNode().orElse(null);
        }
        return String.join(".", partes);
    }

    static String params(CallableDeclaration<?> m) {
        return m.getParameters().stream().map(x -> x.getType().asString() + (x.isVarArgs() ? "..." : ""))
                .collect(Collectors.joining(","));
    }

    static String assinatura(CallableDeclaration<?> m) { return m.getNameAsString() + "(" + params(m) + ")"; }

    /** Lista de membros (corpo) em que o metodo esta declarado. */
    static List<BodyDeclaration<?>> irmaos(CallableDeclaration<?> m) {
        Node p = m.getParentNode().orElseThrow();
        if (p instanceof TypeDeclaration) return ((TypeDeclaration<?>) p).getMembers();
        if (p instanceof EnumConstantDeclaration) return ((EnumConstantDeclaration) p).getClassBody();
        if (p instanceof ObjectCreationExpr) return ((ObjectCreationExpr) p).getAnonymousClassBody().orElseThrow();
        throw new IllegalStateException("conteiner nao suportado: " + p.getClass());
    }

    static int offset(String texto, Position pos) {
        int linha = 1, i = 0;
        while (linha < pos.line) { if (texto.charAt(i) == '\n') linha++; i++; }
        return i + pos.column - 1;
    }

    static String trecho(String texto, Node n) {
        int ini = offset(texto, n.getBegin().orElseThrow());
        int fim = offset(texto, n.getEnd().orElseThrow()) + 1;
        return texto.substring(ini, fim);
    }

    static String tsv(String s) { return s.replace("\t", " ").replace("\r", " ").replace("\n", " "); }

    // ------------------------------------------------------------------ metodos

    static void metodos(Path raiz, Path saida) throws IOException {
        JavaParser jp = parser();
        List<String> linhas = new ArrayList<>();
        linhas.add("arquivo\tconteiner\tnome\tparametros\tlinha_inicio\tlinha_nome\tlinha_fim\ttipo");
        List<Path> arquivos;
        try (Stream<Path> s = Files.walk(raiz)) {
            arquivos = s.filter(p -> p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
        }
        for (Path f : arquivos) {
            ParseResult<CompilationUnit> r = jp.parse(f);
            if (!r.isSuccessful()) { System.err.println("falha ao analisar " + f + ": " + r.getProblems()); continue; }
            String rel = raiz.relativize(f).toString().replace('\\', '/');
            for (CallableDeclaration<?> m : r.getResult().get().findAll(CallableDeclaration.class)) {
                linhas.add(String.join("\t", rel, conteiner(m), m.getNameAsString(), tsv(params(m)),
                        String.valueOf(m.getBegin().get().line), String.valueOf(m.getName().getBegin().get().line),
                        String.valueOf(m.getEnd().get().line),
                        m instanceof ConstructorDeclaration ? "construtor" : "metodo"));
            }
        }
        Files.write(saida, linhas, StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------ integrar

    static Optional<CompilationUnit> analisarResposta(JavaParser jp, String codigo, List<String> rel) {
        ParseResult<CompilationUnit> r = jp.parse(codigo);
        if (r.isSuccessful() && !r.getResult().get().getTypes().isEmpty()) {
            rel.add("forma_resposta\tunidade_completa");
            return r.getResult();
        }
        // Resposta formada apenas por membros: envolve numa classe artificial.
        String envolto = "class __Resposta__ {\n" + codigo + "\n}\n";
        r = jp.parse(envolto);
        if (r.isSuccessful()) { rel.add("forma_resposta\tmembros"); return r.getResult(); }
        // Membros de uma constante de enum costumam vir com a propria constante; tenta um enum artificial.
        r = jp.parse("enum __Resposta__ {\n" + codigo + "\n}\n");
        if (r.isSuccessful()) { rel.add("forma_resposta\tconstantes_enum"); return r.getResult(); }
        rel.add("erro_sintaxe\t" + tsv(String.valueOf(jp.parse(envolto).getProblems())));
        return Optional.empty();
    }

    static int integrar(Path original, int linhaAlvo, Path respostaArq, Path saida, Path relatorio) throws IOException {
        List<String> rel = new ArrayList<>();
        try {
            return integrar0(original, linhaAlvo, respostaArq, saida, rel);
        } finally {
            Files.write(relatorio, rel, StandardCharsets.UTF_8);
        }
    }

    static int falha(List<String> rel, String motivo) { rel.add(0, "resultado\tfalha\t" + motivo); return 2; }

    static int integrar0(Path original, int linhaAlvo, Path respostaArq, Path saida, List<String> rel) throws IOException {
        JavaParser jp = parser();
        String textoOrig = new String(Files.readAllBytes(original), StandardCharsets.UTF_8);
        CompilationUnit cuOrig = jp.parse(textoOrig).getResult().orElseThrow();

        CallableDeclaration<?> alvo = null;
        for (CallableDeclaration<?> m : cuOrig.findAll(CallableDeclaration.class))
            if (m.getBegin().get().line == linhaAlvo) { alvo = m; break; }
        if (alvo == null) return falha(rel, "alvo_nao_encontrado_no_original");
        String assinAlvo = assinatura(alvo);
        final String nomeAlvo = alvo.getNameAsString();
        String contAlvo = conteiner(alvo);
        rel.add("alvo\t" + contAlvo + "#" + assinAlvo);

        String codigo = new String(Files.readAllBytes(respostaArq), StandardCharsets.UTF_8);
        if (codigo.isBlank()) return falha(rel, "sem_codigo");
        Optional<CompilationUnit> cuResp = analisarResposta(jp, codigo, rel);
        if (cuResp.isEmpty()) return falha(rel, "erro_sintaxe");
        // Texto exato que foi analisado, para recortar os trechos pelas posicoes.
        String fonteResp = cuResp.get().getTokenRange().map(Object::toString).orElse("");

        // Candidatos: mesmo nome e mesmos tipos de parametros.
        List<CallableDeclaration<?>> candidatos = new ArrayList<>();
        for (CallableDeclaration<?> m : cuResp.get().findAll(CallableDeclaration.class))
            if (assinatura(m).equals(assinAlvo) && m.isConstructorDeclaration() == alvo.isConstructorDeclaration())
                candidatos.add(m);
        if (candidatos.isEmpty()) {
            boolean mesmoNome = cuResp.get().findAll(CallableDeclaration.class).stream()
                    .anyMatch(m -> m.getNameAsString().equals(nomeAlvo));
            return falha(rel, mesmoNome ? "assinatura_alterada" : "metodo_alvo_ausente");
        }
        CallableDeclaration<?> novo = escolher(candidatos, contAlvo);
        rel.add("candidatos\t" + candidatos.size());
        if (!novo.getModifiers().equals(alvo.getModifiers()))
            rel.add("aviso\tmodificadores_diferentes\t" + alvo.getModifiers() + " -> " + novo.getModifiers());

        // Membros novos: metodos do mesmo conteiner da resposta cuja assinatura nao existe no original.
        Set<String> existentes = new HashSet<>();
        for (BodyDeclaration<?> b : irmaos(alvo))
            if (b instanceof CallableDeclaration) existentes.add(assinatura((CallableDeclaration<?>) b));
        List<BodyDeclaration<?>> novos = new ArrayList<>();
        int ignorados = 0;
        for (BodyDeclaration<?> b : irmaos(novo)) {
            if (b == novo) continue;
            if (b instanceof CallableDeclaration) {
                if (existentes.contains(assinatura((CallableDeclaration<?>) b))) ignorados++;
                else novos.add(b);
            }
        }
        // Na resposta formada so por membros, metodos auxiliares podem vir fora do conteiner do alvo
        // (por exemplo, no corpo do enum artificial). Eles tambem sao tratados como novos.
        if (cuResp.get().getType(0).getNameAsString().equals("__Resposta__")) {
            for (CallableDeclaration<?> m : cuResp.get().findAll(CallableDeclaration.class)) {
                if (m == novo || novos.contains(m)) continue;
                if (!irmaos(m).equals(irmaos(novo)) && !existentes.contains(assinatura(m))) novos.add(m);
            }
        }
        rel.add("metodos_novos\t" + novos.size());
        rel.add("membros_existentes_ignorados\t" + ignorados);
        for (BodyDeclaration<?> b : novos) rel.add("novo\t" + assinatura((CallableDeclaration<?>) b));

        String fonteAnalisada = fonteResp;
        StringBuilder sub = new StringBuilder(trechoComComentario(fonteAnalisada, novo, false));
        String recuo = recuoDaLinha(textoOrig, alvo.getBegin().get().line);
        for (BodyDeclaration<?> b : novos) sub.append("\n\n").append(recuo).append(trechoComComentario(fonteAnalisada, b, true));

        int ini = offset(textoOrig, alvo.getBegin().get());
        int fim = offset(textoOrig, alvo.getEnd().get()) + 1;
        String resultado = textoOrig.substring(0, ini) + sub + textoOrig.substring(fim);
        if (jp.parse(resultado).getResult().isEmpty() || !jp.parse(resultado).isSuccessful())
            return falha(rel, "resultado_sem_sintaxe_valida");
        Files.write(saida, resultado.getBytes(StandardCharsets.UTF_8));
        rel.add(0, "resultado\tintegrado");
        return 0;
    }

    static CallableDeclaration<?> escolher(List<CallableDeclaration<?>> c, String contAlvo) {
        if (c.size() == 1) return c.get(0);
        String[] alvo = contAlvo.split("\\.");
        CallableDeclaration<?> melhor = c.get(0);
        int melhorPont = -1;
        for (CallableDeclaration<?> m : c) {
            String[] p = conteiner(m).split("\\.");
            int k = 0;
            while (k < p.length && k < alvo.length && p[p.length - 1 - k].equals(alvo[alvo.length - 1 - k])) k++;
            if (k > melhorPont) { melhorPont = k; melhor = m; }
        }
        return melhor;
    }

    static String trechoComComentario(String fonte, Node n, boolean incluirComentario) {
        String corpo = trecho(fonte, n);
        if (incluirComentario && n.getComment().isPresent() && n.getComment().get().getBegin().isPresent())
            return trecho(fonte, n.getComment().get()) + "\n" + corpo;
        return corpo;
    }

    static String recuoDaLinha(String texto, int linha) {
        String l = texto.split("\n", -1)[linha - 1];
        int i = 0;
        while (i < l.length() && (l.charAt(i) == ' ' || l.charAt(i) == '\t')) i++;
        return l.substring(0, i);
    }
}
