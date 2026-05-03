package dev.aozhetov.logolsp.parser;

public enum TokenType {
    // literals
    NUMBER, STRING_LITERAL, VARIABLE, WORD,
    // punctuation
    LBRACKET, RBRACKET,
    // operators
    PLUS, MINUS, STAR, SLASH, EQ, LT, GT, LE, GE,
    // keywords (kept as WORD post-lex; lexer assigns these only for hard syntax words)
    TO, END,
    // structural
    NEWLINE, EOF,
    // error sentinel
    ERROR
}
