package dev.aozhetov.logolsp.parser.ast;

import java.util.List;

public sealed interface Statement extends Node, Program.TopLevel
        permits Statement.Call, Statement.Repeat, Statement.If, Statement.IfElse,
                Statement.Make, Statement.Output, Statement.Stop {

    record Call(String target, Range targetRange, List<Expression> args, Range range) implements Statement {}
    record Repeat(Expression count, List<Statement> body, Range range) implements Statement {}
    record If(Expression cond, List<Statement> body, Range range) implements Statement {}
    record IfElse(Expression cond, List<Statement> thenBody, List<Statement> elseBody, Range range) implements Statement {}
    record Make(String varName, Range varNameRange, Expression value, Range range) implements Statement {}
    record Output(Expression value, Range range) implements Statement {}
    record Stop(Range range) implements Statement {}
}
