package http.server.parser;

enum ParsingState {
    REQUEST_LINE,
    HEADERS,
    BODY,
    DONE
}
