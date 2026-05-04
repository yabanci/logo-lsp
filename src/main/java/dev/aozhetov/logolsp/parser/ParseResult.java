package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.parser.ast.Program;

import java.util.List;

public record ParseResult(Program program, ArityMap arityMap, List<ParseError> errors) {}
