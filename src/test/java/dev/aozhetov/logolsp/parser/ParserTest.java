package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.parser.ast.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ParserTest {

    @Test
    void parses_simple_call() {
        ParseResult r = Parser.parse("fd 100");
        assertThat(r.errors()).isEmpty();
        assertThat(r.program().items()).hasSize(1);
        Statement.Call call = (Statement.Call) r.program().items().get(0);
        assertThat(call.target()).isEqualTo("fd");
        assertThat(call.args()).hasSize(1);
        assertThat(((Expression.NumberLit) call.args().get(0)).value()).isEqualTo(100.0);
    }

    @Test
    void parses_chained_calls_using_arity() {
        ParseResult r = Parser.parse("fd 100 rt 90");
        assertThat(r.errors()).isEmpty();
        assertThat(r.program().items()).hasSize(2);
    }

    @Test
    void parses_procedure_definition() {
        ParseResult r = Parser.parse("to square :side repeat 4 [ fd :side rt 90 ] end");
        assertThat(r.errors()).isEmpty();
        ProcedureDef def = (ProcedureDef) r.program().items().get(0);
        assertThat(def.name()).isEqualTo("square");
        assertThat(def.params()).hasSize(1);
        assertThat(def.params().get(0).name()).isEqualTo("side");
        assertThat(def.body()).hasSize(1);
        assertThat(def.body().get(0)).isInstanceOf(Statement.Repeat.class);
    }

    @Test
    void parses_user_procedure_call_with_arity_from_discovery() {
        ParseResult r = Parser.parse("""
                to triple :a :b :c end
                triple 1 2 3
                """);
        assertThat(r.errors()).isEmpty();
        Statement.Call call = (Statement.Call) r.program().items().get(1);
        assertThat(call.args()).hasSize(3);
    }

    @Test
    void parses_make_with_string_literal_target() {
        ParseResult r = Parser.parse("make \"x 10");
        assertThat(r.errors()).isEmpty();
        Statement.Make m = (Statement.Make) r.program().items().get(0);
        assertThat(m.varName()).isEqualTo("x");
    }

    @Test
    void parses_ifelse_with_two_blocks() {
        ParseResult r = Parser.parse("ifelse :x = 0 [ print 0 ] [ print 1 ]");
        assertThat(r.errors()).isEmpty();
        assertThat(r.program().items().get(0)).isInstanceOf(Statement.IfElse.class);
    }

    @Test
    void parses_infix_with_precedence() {
        ParseResult r = Parser.parse("make \"x 1 + 2 * 3");
        Statement.Make m = (Statement.Make) r.program().items().get(0);
        Expression.BinaryOp top = (Expression.BinaryOp) m.value();
        assertThat(top.op()).isEqualTo("+");
        Expression.BinaryOp right = (Expression.BinaryOp) top.right();
        assertThat(right.op()).isEqualTo("*");
    }

    @Test
    void parses_variable_reference() {
        ParseResult r = Parser.parse("fd :side");
        Statement.Call call = (Statement.Call) r.program().items().get(0);
        Expression.VarRef ref = (Expression.VarRef) call.args().get(0);
        assertThat(ref.name()).isEqualTo("side");
    }
}
