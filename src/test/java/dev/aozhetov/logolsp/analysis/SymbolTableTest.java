package dev.aozhetov.logolsp.analysis;

import dev.aozhetov.logolsp.parser.Parser;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SymbolTableTest {

    private SymbolTable build(String src) {
        return SymbolTable.build(Parser.parse(src).program());
    }

    @Test
    void registers_user_procedures() {
        SymbolTable st = build("to greet end");
        assertThat(st.lookupProc("greet")).isPresent();
        assertThat(st.lookupProc("greet").get().kind()).isEqualTo(SymbolTable.ProcKind.USER);
    }

    @Test
    void registers_builtins() {
        SymbolTable st = build("");
        assertThat(st.lookupProc("fd")).isPresent();
        assertThat(st.lookupProc("fd").get().kind()).isEqualTo(SymbolTable.ProcKind.BUILTIN);
    }

    @Test
    void user_proc_overrides_builtin_in_table() {
        SymbolTable st = build("to fd :x end");
        assertThat(st.lookupProc("fd").get().kind()).isEqualTo(SymbolTable.ProcKind.USER);
    }

    @Test
    void parameters_visible_only_in_their_procedure() {
        SymbolTable st = build("to square :side end");
        assertThat(st.lookupVar("side", "square")).isPresent();
        assertThat(st.lookupVar("side", null)).isEmpty();
    }

    @Test
    void make_creates_global_visible_everywhere() {
        SymbolTable st = build("make \"counter 0");
        assertThat(st.lookupVar("counter", null)).isPresent();
        assertThat(st.lookupVar("counter", "any")).isPresent();
    }

    @Test
    void parameter_shadows_global_inside_procedure() {
        SymbolTable st = build("""
                make "x 0
                to f :x end
                """);
        assertThat(st.lookupVar("x", "f").get().isParameter()).isTrue();
        assertThat(st.lookupVar("x", null).get().isParameter()).isFalse();
    }

    @Test
    void lookup_is_case_insensitive() {
        SymbolTable st = build("to MyProc :Side end");
        assertThat(st.lookupProc("MYPROC")).isPresent();
        assertThat(st.lookupVar("SIDE", "myproc")).isPresent();
    }
}
