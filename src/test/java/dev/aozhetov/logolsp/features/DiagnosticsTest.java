package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import org.eclipse.lsp4j.Diagnostic;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DiagnosticsTest {

    private List<Diagnostic> diag(String src) {
        return DiagnosticsProvider.compute(Document.analyze("file:///t.logo", src));
    }

    @Test
    void clean_program_has_no_diagnostics() {
        assertThat(diag("to square :side fd :side rt 90 end\nsquare 10")).isEmpty();
    }

    @Test
    void unknown_procedure_emits_LOGO002() {
        List<Diagnostic> d = diag("nonexistent");
        assertThat(d).hasSize(1);
        assertThat(d.get(0).getCode().getLeft()).isEqualTo("LOGO002");
    }

    @Test
    void unknown_variable_emits_LOGO003() {
        List<Diagnostic> d = diag("fd :missing");
        assertThat(d).extracting(x -> x.getCode().getLeft()).contains("LOGO003");
    }

    @Test
    void arity_mismatch_emits_LOGO004_warning() {
        List<Diagnostic> d = diag("setxy 10");
        assertThat(d).extracting(x -> x.getCode().getLeft()).contains("LOGO004");
    }

    @Test
    void parse_error_emits_LOGO001() {
        List<Diagnostic> d = diag("to broken fd 10\n");
        assertThat(d).extracting(x -> x.getCode().getLeft()).contains("LOGO001");
    }

    @Test
    void boolean_words_and_or_are_known_builtins() {
        List<Diagnostic> d = diag("if and 1 1 [ fd 10 ]");
        assertThat(d).extracting(x -> x.getCode().getLeft()).doesNotContain("LOGO002");
    }
}
