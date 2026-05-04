package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.parser.ast.Range;

public record ParseError(String message, Range range) {}
