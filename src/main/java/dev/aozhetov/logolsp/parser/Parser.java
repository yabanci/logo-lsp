package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.parser.ast.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Parser {
    private final List<Token> tokens;
    private final ArityMap arityMap;
    private final List<ParseError> errors = new ArrayList<>();
    private int pos = 0;

    private Parser(List<Token> tokens, ArityMap arityMap) {
        this.tokens = tokens;
        this.arityMap = arityMap;
    }

    public static ParseResult parse(String source) {
        List<Token> tokens = new Lexer(source).lex();
        ArityMap am = ArityDiscovery.scan(tokens);
        Parser p = new Parser(tokens, am);
        Program program = p.parseProgram();
        return new ParseResult(program, am, List.copyOf(p.errors));
    }

    // ─── program ────────────────────────────────────────────────────────────

    private Program parseProgram() {
        int start = peek().offset();
        List<Program.TopLevel> items = new ArrayList<>();
        skipNewlines();
        while (!atEnd()) {
            if (peek().type() == TokenType.TO) {
                items.add(parseProcedureDef());
            } else {
                Statement s = parseStatement();
                if (s != null) items.add(s);
            }
            skipNewlines();
        }
        int end = atEnd() ? peek().offset() : peek().endOffset();
        return new Program(items, Range.of(start, Math.max(0, end - start)));
    }

    // ─── procedure ──────────────────────────────────────────────────────────

    private ProcedureDef parseProcedureDef() {
        Token toTok = consume(TokenType.TO);
        skipNewlines();
        if (peek().type() != TokenType.WORD) {
            error("expected procedure name after 'to'", peek());
            recoverTo(TokenType.END);
            consumeIfPresent(TokenType.END);
            return new ProcedureDef("<error>", Range.of(toTok.offset(), 0), List.of(), List.of(),
                    Range.of(toTok.offset(), 0));
        }
        Token nameTok = advance();
        List<ProcedureDef.Parameter> params = new ArrayList<>();
        while (peek().type() == TokenType.VARIABLE) {
            Token p = advance();
            params.add(new ProcedureDef.Parameter(p.text().substring(1), tokRange(p)));
        }
        skipNewlines();
        List<Statement> body = new ArrayList<>();
        while (!atEnd() && peek().type() != TokenType.END && peek().type() != TokenType.TO) {
            Statement s = parseStatement();
            if (s != null) body.add(s);
            skipNewlines();
        }
        if (peek().type() == TokenType.END) {
            Token endTok = advance();
            return new ProcedureDef(
                    nameTok.text(), tokRange(nameTok), params, body,
                    Range.of(toTok.offset(), endTok.endOffset() - toTok.offset()));
        } else {
            error("expected 'end' to close procedure '" + nameTok.text() + "'", peek());
            return new ProcedureDef(
                    nameTok.text(), tokRange(nameTok), params, body,
                    Range.of(toTok.offset(), peek().offset() - toTok.offset()));
        }
    }

    // ─── statements ─────────────────────────────────────────────────────────

    private Statement parseStatement() {
        Token t = peek();
        if (t.type() == TokenType.WORD) {
            String name = t.text().toLowerCase(Locale.ROOT);
            switch (name) {
                case "repeat" -> { return parseRepeat(); }
                case "if" -> { return parseIf(); }
                case "ifelse" -> { return parseIfElse(); }
                case "make" -> { return parseMake(); }
                case "output" -> { return parseOutput(); }
                case "stop" -> { Token tok = advance(); return new Statement.Stop(tokRange(tok)); }
            }
            return parseCall();
        }
        error("unexpected token at statement position: " + t.text(), t);
        advance();
        return null;
    }

    private Statement parseCall() {
        Token nameTok = advance();
        Integer arity = arityMap.lookup(nameTok.text());
        int n = arity != null ? arity : 0;
        List<Expression> args = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (atEnd() || peek().type() == TokenType.NEWLINE
                    || peek().type() == TokenType.END
                    || peek().type() == TokenType.RBRACKET) {
                error("expected " + n + " argument(s) for '" + nameTok.text() + "', got " + i, nameTok);
                break;
            }
            args.add(parseExpression());
        }
        Range r = args.isEmpty()
                ? tokRange(nameTok)
                : Range.span(tokRange(nameTok), args.get(args.size() - 1).range());
        return new Statement.Call(nameTok.text(), tokRange(nameTok), args, r);
    }

    private Statement.Repeat parseRepeat() {
        Token tok = advance();
        Expression count = parseExpression();
        List<Statement> body = parseBlockBody();
        return new Statement.Repeat(count, body, Range.of(tok.offset(), peek().offset() - tok.offset()));
    }

    private Statement.If parseIf() {
        Token tok = advance();
        Expression cond = parseExpression();
        List<Statement> body = parseBlockBody();
        return new Statement.If(cond, body, Range.of(tok.offset(), peek().offset() - tok.offset()));
    }

    private Statement.IfElse parseIfElse() {
        Token tok = advance();
        Expression cond = parseExpression();
        List<Statement> thenBody = parseBlockBody();
        List<Statement> elseBody = parseBlockBody();
        return new Statement.IfElse(cond, thenBody, elseBody, Range.of(tok.offset(), peek().offset() - tok.offset()));
    }

    private Statement.Make parseMake() {
        Token tok = advance();
        if (peek().type() != TokenType.STRING_LITERAL) {
            error("'make' expects \"name as first argument", peek());
            return new Statement.Make("<error>", tokRange(tok),
                    new Expression.NumberLit(0, tokRange(tok)),
                    tokRange(tok));
        }
        Token nameTok = advance();
        String name = nameTok.text().substring(1);
        Expression value = parseExpression();
        return new Statement.Make(name, tokRange(nameTok), value,
                Range.span(tokRange(tok), value.range()));
    }

    private Statement.Output parseOutput() {
        Token tok = advance();
        Expression value = parseExpression();
        return new Statement.Output(value, Range.span(tokRange(tok), value.range()));
    }

    private List<Statement> parseBlockBody() {
        skipNewlines();
        if (peek().type() != TokenType.LBRACKET) {
            error("expected '['", peek());
            return List.of();
        }
        Token open = advance(); // [
        skipNewlines();
        List<Statement> body = new ArrayList<>();
        while (!atEnd() && peek().type() != TokenType.RBRACKET) {
            Statement s = parseStatement();
            if (s != null) body.add(s);
            skipNewlines();
        }
        if (peek().type() != TokenType.RBRACKET) {
            error("expected ']' to close block opened at offset " + open.offset(), peek());
        } else {
            advance();
        }
        return body;
    }

    // ─── expressions (precedence climbing) ──────────────────────────────────

    private Expression parseExpression() {
        return parseExpression(0);
    }

    private Expression parseExpression(int minPrec) {
        Expression left = parsePrimary();
        while (!atEnd()) {
            Token t = peek();
            int prec = precedenceOf(t.type());
            if (prec < minPrec) break;
            advance();
            Expression right = parseExpression(prec + 1);
            left = new Expression.BinaryOp(t.text(), left, right, Range.span(left.range(), right.range()));
        }
        return left;
    }

    private static int precedenceOf(TokenType t) {
        return switch (t) {
            case LT, GT, LE, GE, EQ -> 1;
            case PLUS, MINUS -> 2;
            case STAR, SLASH -> 3;
            default -> -1;
        };
    }

    private Expression parsePrimary() {
        Token t = peek();
        return switch (t.type()) {
            case NUMBER -> { advance(); yield new Expression.NumberLit(Double.parseDouble(t.text()), tokRange(t)); }
            case STRING_LITERAL -> { advance(); yield new Expression.StringLit(t.text().substring(1), tokRange(t)); }
            case VARIABLE -> { advance(); yield new Expression.VarRef(t.text().substring(1), tokRange(t)); }
            case LBRACKET -> parseListLit();
            case WORD -> parseCallExpr();
            default -> {
                error("expected expression, got " + t.text(), t);
                advance();
                yield new Expression.NumberLit(0, tokRange(t));
            }
        };
    }

    private Expression parseListLit() {
        Token open = advance();
        List<Expression> items = new ArrayList<>();
        while (!atEnd() && peek().type() != TokenType.RBRACKET) {
            if (peek().type() == TokenType.NEWLINE) { advance(); continue; }
            items.add(parsePrimary());
        }
        Token close = consumeIfPresent(TokenType.RBRACKET);
        int end = close != null ? close.endOffset() : peek().offset();
        return new Expression.ListLit(items, Range.of(open.offset(), end - open.offset()));
    }

    private Expression parseCallExpr() {
        Token nameTok = advance();
        Integer arity = arityMap.lookup(nameTok.text());
        int n = arity != null ? arity : 0;
        List<Expression> args = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (atEnd() || peek().type() == TokenType.NEWLINE
                    || peek().type() == TokenType.RBRACKET) break;
            args.add(parseExpression());
        }
        Range r = args.isEmpty() ? tokRange(nameTok)
                : Range.span(tokRange(nameTok), args.get(args.size() - 1).range());
        return new Expression.CallExpr(nameTok.text(), tokRange(nameTok), args, r);
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private Token peek() { return tokens.get(pos); }
    private boolean atEnd() { return peek().type() == TokenType.EOF; }
    private Token advance() { return tokens.get(pos++); }

    private Token consume(TokenType expected) {
        if (peek().type() != expected) {
            error("expected " + expected + " got " + peek().type(), peek());
        }
        return advance();
    }

    private Token consumeIfPresent(TokenType t) {
        return peek().type() == t ? advance() : null;
    }

    private void skipNewlines() {
        while (peek().type() == TokenType.NEWLINE) advance();
    }

    private void recoverTo(TokenType target) {
        while (!atEnd() && peek().type() != target && peek().type() != TokenType.TO) advance();
    }

    private void error(String msg, Token at) {
        errors.add(new ParseError(msg, tokRange(at)));
    }

    private static Range tokRange(Token t) {
        return Range.of(t.offset(), t.length());
    }
}
