package dev.aozhetov.logolsp.parser;

public record Token(
        TokenType type,
        String text,
        int offset,
        int length,
        int line,
        int column) {

    public int endOffset() {
        return offset + length;
    }
}
