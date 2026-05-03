package dev.aozhetov.logolsp.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Lexer {
    private final String src;
    private int pos = 0;
    private int line = 1;
    private int col = 1;

    public Lexer(String src) {
        this.src = src;
    }

    public List<Token> lex() {
        List<Token> out = new ArrayList<>();
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == ';') { skipComment(); continue; }
            if (c == '\n') { out.add(single(TokenType.NEWLINE, 1)); advance(); continue; }
            if (Character.isWhitespace(c)) { advance(); continue; }
            if (c == '[') { out.add(single(TokenType.LBRACKET, 1)); advance(); continue; }
            if (c == ']') { out.add(single(TokenType.RBRACKET, 1)); advance(); continue; }
            if (c == '+') { out.add(single(TokenType.PLUS, 1)); advance(); continue; }
            if (c == '-') {
                if (pos + 1 < src.length() && Character.isDigit(src.charAt(pos + 1))
                        && (out.isEmpty() || canPrecedeUnary(out.get(out.size() - 1).type()))) {
                    out.add(readNumber());
                } else {
                    out.add(single(TokenType.MINUS, 1)); advance();
                }
                continue;
            }
            if (c == '*') { out.add(single(TokenType.STAR, 1)); advance(); continue; }
            if (c == '/') { out.add(single(TokenType.SLASH, 1)); advance(); continue; }
            if (c == '=') { out.add(single(TokenType.EQ, 1)); advance(); continue; }
            if (c == '<') {
                if (peek(1) == '=') { out.add(single(TokenType.LE, 2)); advance(); advance(); }
                else { out.add(single(TokenType.LT, 1)); advance(); }
                continue;
            }
            if (c == '>') {
                if (peek(1) == '=') { out.add(single(TokenType.GE, 2)); advance(); advance(); }
                else { out.add(single(TokenType.GT, 1)); advance(); }
                continue;
            }
            if (c == ':') { out.add(readVariable()); continue; }
            if (c == '"') { out.add(readStringLiteral()); continue; }
            if (Character.isDigit(c)) { out.add(readNumber()); continue; }
            if (isWordStart(c)) { out.add(readWord()); continue; }
            // unknown char: emit ERROR, advance
            out.add(single(TokenType.ERROR, 1));
            advance();
        }
        out.add(new Token(TokenType.EOF, "", pos, 0, line, col));
        return out;
    }

    private static boolean canPrecedeUnary(TokenType t) {
        return switch (t) {
            case NUMBER, WORD, VARIABLE, STRING_LITERAL, RBRACKET -> false;
            default -> true;
        };
    }

    private Token readNumber() {
        int start = pos, sLine = line, sCol = col;
        if (src.charAt(pos) == '-') advance();
        while (pos < src.length() && Character.isDigit(src.charAt(pos))) advance();
        if (pos < src.length() && src.charAt(pos) == '.') {
            advance();
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) advance();
        }
        return new Token(TokenType.NUMBER, src.substring(start, pos), start, pos - start, sLine, sCol);
    }

    private Token readVariable() {
        int start = pos, sLine = line, sCol = col;
        advance(); // ':'
        while (pos < src.length() && isWordPart(src.charAt(pos))) advance();
        return new Token(TokenType.VARIABLE, src.substring(start, pos), start, pos - start, sLine, sCol);
    }

    private Token readStringLiteral() {
        int start = pos, sLine = line, sCol = col;
        advance(); // '"'
        while (pos < src.length() && isWordPart(src.charAt(pos))) advance();
        return new Token(TokenType.STRING_LITERAL, src.substring(start, pos), start, pos - start, sLine, sCol);
    }

    private Token readWord() {
        int start = pos, sLine = line, sCol = col;
        while (pos < src.length() && isWordPart(src.charAt(pos))) advance();
        String text = src.substring(start, pos);
        TokenType type = switch (text.toLowerCase(Locale.ROOT)) {
            case "to" -> TokenType.TO;
            case "end" -> TokenType.END;
            default -> TokenType.WORD;
        };
        return new Token(type, text, start, pos - start, sLine, sCol);
    }

    private void skipComment() {
        while (pos < src.length() && src.charAt(pos) != '\n') advance();
    }

    private Token single(TokenType type, int len) {
        return new Token(type, src.substring(pos, pos + len), pos, len, line, col);
    }

    private void advance() {
        if (pos < src.length()) {
            if (src.charAt(pos) == '\n') { line++; col = 1; } else { col++; }
            pos++;
        }
    }

    private char peek(int n) {
        int p = pos + n;
        return p < src.length() ? src.charAt(p) : '\0';
    }

    private static boolean isWordStart(char c) {
        return Character.isLetter(c) || c == '_';
    }

    private static boolean isWordPart(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '.' || c == '?';
    }
}
