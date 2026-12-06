/**
 * Processes a token.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean process(Token t, HtmlTreeBuilder tb) {
    // Check if the token is a whitespace character
    if (isWhitespace(t)) {
        return processWhitespace(t, tb);
    }

    // Get the current state
    HtmlTreeBuilderState currentState = tb.state();

    // Process the token based on the current state
    return currentState.process(t, tb);
}

/**
 * Processes a whitespace token.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
    // If the token is a whitespace character, insert it into the document
    tb.insertCharacterNode(t.asCharacter());
    return true;
}

/**
 * Processes a token in the {@link HtmlTreeBuilderState#Initial} state.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean processInitial(Token t, HtmlTreeBuilder tb) {
    // Check if the token is a doctype
    if (t.isDoctype()) {
        // Process the doctype token
        processDoctype(t, tb);
    } else {
        // Transition to the {@link HtmlTreeBuilderState#BeforeHtml} state
        tb.transition(HtmlTreeBuilderState.BeforeHtml);
    }
    return true;
}

/**
 * Processes a doctype token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processDoctype(Token t, HtmlTreeBuilder tb) {
    // Get the doctype token
    Token.Doctype doctype = t.asDoctype();

    // Create a new doctype element
    DocumentType documentType = new DocumentType(doctype.getName(), doctype.getPublicIdentifier(), doctype.getSystemIdentifier());
    documentType.setPubSysKey(doctype.getPubSysKey());

    // Add the doctype element to the document
    tb.getDocument().appendChild(documentType);
    tb.onNodeInserted(documentType);
}

/**
 * Processes a token in the {@link HtmlTreeBuilderState#BeforeHtml} state.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
    // Check if the token is a doctype
    if (t.isDoctype()) {
        // Error: doctype not allowed in before html state
        tb.error(HtmlTreeBuilderState.BeforeHtml);
        return false;
    }

    // Check if the token is a comment
    if (t.isComment()) {
        // Insert the comment into the document
        tb.insertCommentNode(t.asComment());
    }

    // Check if the token is a start tag
    if (t.isStartTag()) {
        // Get the start tag token
        Token.StartTag startTag = t.asStartTag();

        // Check if the start tag is the "html" tag
        if (startTag.normalName().equals("html")) {
            // Insert the "html" tag into the document
            tb.insertElementFor(startTag);
            // Transition to the {@link HtmlTreeBuilderState#BeforeHead} state
            tb.transition(HtmlTreeBuilderState.BeforeHead);
        } else {
            // Error: unexpected start tag
            tb.error(HtmlTreeBuilderState.BeforeHtml);
            return false;
        }
    }

    return true;
}

/**
 * Processes a token in the {@link HtmlTreeBuilderState#BeforeHead} state.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
    // Check if the token is a whitespace character
    if (t.isCharacter()) {
        // Insert the whitespace character into the document
        tb.insertCharacterNode(t.asCharacter());
    }

    // Check if the token is a comment
    if (t.isComment()) {
        // Insert the comment into the document
        tb.insertCommentNode(t.asComment());
    }

    // Check if the token is a doctype
    if (t.isDoctype()) {
        // Error: doctype not allowed in before head state
        tb.error(HtmlTreeBuilderState.BeforeHead);
        return false;
    }

    // Check if the token is a start tag
    if (t.isStartTag()) {
        // Get the start tag token
        Token.StartTag startTag = t.asStartTag();

        // Check if the start tag is the "html" tag
        if (startTag.normalName().equals("html")) {
            // Re-process the token
            return tb.process(t);
        } else if (startTag.normalName().equals("head")) {
            // Insert the "head" tag into the document
            tb.insertElementFor(startTag);
            // Set the head element
            tb.setHeadElement(tb.currentElement());
            // Transition to the {@link HtmlTreeBuilderState#InHead} state
            tb.transition(HtmlTreeBuilderState.InHead);
        } else {
            // Error: unexpected start tag
            tb.error(HtmlTreeBuilderState.BeforeHead);
            return false;
        }
    }

    return true;
}

// ... (other states)

/**
 * Processes a token in the {@link HtmlTreeBuilderState#InBody} state.
 *
 * @param t the token to process
 * @param tb the tree builder
 * @return true if the process was successful
 */
boolean processInBody(Token t, HtmlTreeBuilder tb) {
    // Switch statement to handle different token types
    switch (t.type) {
        case Character:
            // Process the character token
            processCharacter(t, tb);
            break;
        case Comment:
            // Process the comment token
            processComment(t, tb);
            break;
        case Doctype:
            // Error: doctype not allowed in in body state
            tb.error(HtmlTreeBuilderState.InBody);
            return false;
        case StartTag:
            // Process the start tag token
            processStartTag(t, tb);
            break;
        case EndTag:
            // Process the end tag token
            processEndTag(t, tb);
            break;
        case EOF:
            // Process the EOF token
            processEof(t, tb);
            break;
        default:
            // Error: unexpected token type
            Validate.wtf("Unexpected token type: " + t.type);
    }
    return true;
}

/**
 * Processes a character token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processCharacter(Token t, HtmlTreeBuilder tb) {
    // Get the character token
    Token.Character character = t.asCharacter();

    // Check if the character is a whitespace character
    if (isWhitespace(character)) {
        // Error: whitespace not allowed in in body state
        tb.error(HtmlTreeBuilderState.InBody);
        return;
    }

    // Insert the character into the document
    tb.insertCharacterNode(character);
}

/**
 * Processes a comment token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processComment(Token t, HtmlTreeBuilder tb) {
    // Insert the comment into the document
    tb.insertCommentNode(t.asComment());
}

/**
 * Processes a start tag token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processStartTag(Token t, HtmlTreeBuilder tb) {
    // Get the start tag token
    Token.StartTag startTag = t.asStartTag();

    // Check if the start tag is the "html" tag
    if (startTag.normalName().equals("html")) {
        // Error: unexpected start tag
        tb.error(HtmlTreeBuilderState.InBody);
        return;
    }

    // Insert the start tag into the document
    tb.insertElementFor(startTag);
}

/**
 * Processes an end tag token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processEndTag(Token t, HtmlTreeBuilder tb) {
    // Get the end tag token
    Token.EndTag endTag = t.asEndTag();

    // Check if the end tag is the "html" tag
    if (endTag.normalName().equals("html")) {
        // Error: unexpected end tag
        tb.error(HtmlTreeBuilderState.InBody);
        return;
    }

    // Pop the current element from the stack
    tb.pop();

    // Check if the end tag is a closing tag
    if (endTag.normalName().equals("body")) {
        // Transition to the {@link HtmlTreeBuilderState#AfterBody} state
        tb.transition(HtmlTreeBuilderState.AfterBody);
    } else {
        // Error: unexpected end tag
        tb.error(HtmlTreeBuilderState.InBody);
    }
}

/**
 * Processes an EOF token.
 *
 * @param t the token to process
 * @param tb the tree builder
 */
void processEof(Token t, HtmlTreeBuilder tb) {
    // Check if the tree builder is in a template mode
    if (tb.templateModeSize() > 0) {
        // Transition to the {@link HtmlTreeBuilderState#InTemplate} state
        tb.transition(HtmlTreeBuilderState.InTemplate);
    }

    // Check if the tree builder is in a foreign content mode
    if (tb.currentElNs() != null) {
        // Transition to the {@link HtmlTreeBuilderState#ForeignContent} state
        tb.transition(HtmlTreeBuilderState