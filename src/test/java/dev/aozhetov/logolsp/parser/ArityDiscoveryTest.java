package dev.aozhetov.logolsp.parser;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArityDiscoveryTest {

    private ArityMap discover(String src) {
        return ArityDiscovery.scan(new Lexer(src).lex());
    }

    @Test
    void counts_zero_parameter_procedures() {
        ArityMap am = discover("to greet end");
        assertThat(am.lookup("greet")).isEqualTo(0);
    }

    @Test
    void counts_parameters() {
        ArityMap am = discover("to square :side fd :side rt 90 end");
        assertThat(am.lookup("square")).isEqualTo(1);
    }

    @Test
    void counts_multiple_procedures() {
        ArityMap am = discover("""
                to one end
                to two :a :b end
                """);
        assertThat(am.lookup("one")).isEqualTo(0);
        assertThat(am.lookup("two")).isEqualTo(2);
    }

    @Test
    void user_proc_overrides_builtin() {
        ArityMap am = discover("to fd :x end");
        assertThat(am.lookup("fd")).isEqualTo(1);
    }

    @Test
    void resolves_builtin_when_no_user_proc_defined() {
        ArityMap am = discover("");
        assertThat(am.lookup("fd")).isEqualTo(1);
        assertThat(am.lookup("setxy")).isEqualTo(2);
    }

    @Test
    void name_lookup_is_case_insensitive() {
        ArityMap am = discover("to MyProc :a end");
        assertThat(am.lookup("myproc")).isEqualTo(1);
        assertThat(am.lookup("MYPROC")).isEqualTo(1);
    }
}
