package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.parser.ast.ProcedureDef;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ParserErrorRecoveryTest {

    @Test
    void missing_end_reports_error_but_returns_program() {
        ParseResult r = Parser.parse("to square :side fd :side\n");
        assertThat(r.errors()).isNotEmpty();
        assertThat(r.program()).isNotNull();
    }

    @Test
    void recovers_after_missing_end_to_parse_following_procedure() {
        ParseResult r = Parser.parse("""
                to one fd 10
                to two end
                """);
        assertThat(r.errors()).isNotEmpty();
        assertThat(r.program().items()).hasSize(2);
        assertThat(((ProcedureDef) r.program().items().get(1)).name()).isEqualTo("two");
    }

    @Test
    void unknown_call_treated_as_arity_zero() {
        ParseResult r = Parser.parse("nonexistent\nfd 10");
        assertThat(r.program().items()).hasSize(2);
    }

    @Test
    void unbalanced_open_bracket_reports_error_does_not_hang() {
        ParseResult r = Parser.parse("repeat 4 [ fd 10");
        assertThat(r.errors()).isNotEmpty();
    }

    @Test
    void garbage_token_at_statement_position_is_reported_and_skipped() {
        ParseResult r = Parser.parse("@ fd 10");
        assertThat(r.errors()).isNotEmpty();
        assertThat(r.program().items()).hasSize(1);
    }
}
