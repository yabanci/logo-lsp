package dev.aozhetov.logolsp.parser;

import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.aozhetov.logolsp.parser.TokenType.*;
import static org.assertj.core.api.Assertions.assertThat;

class LexerTest {

    private List<Token> lex(String s) {
        return new Lexer(s).lex();
    }

    @Test
    void lexes_numbers_words_variables_strings() {
        List<Token> tokens = lex("fd 100 :x \"hello");
        assertThat(tokens).extracting(Token::type)
                .containsSubsequence(WORD, NUMBER, VARIABLE, STRING_LITERAL, EOF);
        assertThat(tokens.get(0).text()).isEqualTo("fd");
        assertThat(tokens.get(1).text()).isEqualTo("100");
        assertThat(tokens.get(2).text()).isEqualTo(":x");
        assertThat(tokens.get(3).text()).isEqualTo("\"hello");
    }

    @Test
    void lexes_to_and_end_keywords_case_insensitively() {
        List<Token> tokens = lex("TO foo END");
        assertThat(tokens).extracting(Token::type)
                .containsSubsequence(TO, WORD, END, EOF);
    }

    @Test
    void lexes_brackets_and_operators() {
        List<Token> tokens = lex("[ 1 + 2 - 3 * 4 / 5 <= 6 >= 7 < 8 > 9 = 0 ]");
        assertThat(tokens).extracting(Token::type)
                .containsExactly(
                        LBRACKET, NUMBER, PLUS, NUMBER, MINUS, NUMBER, STAR, NUMBER,
                        SLASH, NUMBER, LE, NUMBER, GE, NUMBER, LT, NUMBER, GT, NUMBER,
                        EQ, NUMBER, RBRACKET, EOF);
    }

    @Test
    void skips_comments() {
        List<Token> tokens = lex("fd 10 ; this is a comment\nrt 90");
        assertThat(tokens).extracting(Token::type)
                .containsSubsequence(WORD, NUMBER, NEWLINE, WORD, NUMBER, EOF);
    }

    @Test
    void emits_newline_tokens_for_statement_separation() {
        List<Token> tokens = lex("fd 10\nrt 90");
        assertThat(tokens).filteredOn(t -> t.type() == NEWLINE).hasSize(1);
    }

    @Test
    void records_line_and_column_for_diagnostics() {
        List<Token> tokens = lex("fd 10\nrt 90");
        Token rt = tokens.stream().filter(t -> t.text().equals("rt")).findFirst().orElseThrow();
        assertThat(rt.line()).isEqualTo(2);
        assertThat(rt.column()).isEqualTo(1);
    }

    @Test
    void treats_leading_minus_before_digit_as_negative_number() {
        List<Token> tokens = lex("fd -10");
        assertThat(tokens.get(1).type()).isEqualTo(NUMBER);
        assertThat(tokens.get(1).text()).isEqualTo("-10");
    }

    @Test
    void treats_minus_between_numbers_as_operator() {
        List<Token> tokens = lex("3 - 2");
        assertThat(tokens).extracting(Token::type)
                .containsExactly(NUMBER, MINUS, NUMBER, EOF);
    }
}
