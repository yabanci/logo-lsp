package dev.aozhetov.logolsp.parser.ast;

import java.util.List;

public sealed interface Expression extends Node
        permits Expression.NumberLit, Expression.StringLit, Expression.VarRef,
                Expression.BinaryOp, Expression.ListLit, Expression.CallExpr {

    record NumberLit(double value, Range range) implements Expression {}
    record StringLit(String value, Range range) implements Expression {}
    record VarRef(String name, Range range) implements Expression {}
    record BinaryOp(String op, Expression left, Expression right, Range range) implements Expression {}
    record ListLit(List<Expression> items, Range range) implements Expression {}
    record CallExpr(String target, Range targetRange, List<Expression> args, Range range) implements Expression {}
}
