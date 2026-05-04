package dev.aozhetov.logolsp.parser.ast;

public sealed interface Node permits Program, ProcedureDef, Statement, Expression {
    Range range();
}
