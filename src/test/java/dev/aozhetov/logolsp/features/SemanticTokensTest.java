package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import org.eclipse.lsp4j.SemanticTokens;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SemanticTokensTest {

    private SemanticTokens compute(String src) {
        return SemanticTokensProvider.compute(Document.analyze("file:///t.logo", src));
    }

    @Test
    void emits_tokens_for_simple_call() {
        SemanticTokens st = compute("fd 100");
        assertThat(st.getData()).hasSize(10);
    }

    @Test
    void classifies_to_and_end_as_keyword_and_proc_name_as_function_with_declaration() {
        SemanticTokens st = compute("to square :side end");
        List<Integer> d = st.getData();
        assertThat(d.get(3)).isEqualTo(0);
        assertThat(d.get(8)).isEqualTo(1);
        assertThat(d.get(9)).isEqualTo(1);
    }

    @Test
    void classifies_parameter_reference_as_parameter() {
        SemanticTokens st = compute("to square :side fd :side end");
        boolean sawParameter = false;
        for (int i = 3; i < st.getData().size(); i += 5) {
            if (st.getData().get(i) == 2) { sawParameter = true; break; }
        }
        assertThat(sawParameter).isTrue();
    }

    @Test
    void emits_no_tokens_for_empty_source() {
        SemanticTokens st = compute("");
        assertThat(st.getData()).isEmpty();
    }

    @Test
    void parameter_declaration_carries_declaration_modifier() {
        // "to square :side end" — :side is a parameter declaration
        SemanticTokens st = compute("to square :side end");
        // Walk the data: 5 ints per token, modifier bits at index 4
        // Find the entry whose type index is 'parameter' (idx 2) — its modifier should be 1.
        boolean sawParamDecl = false;
        for (int i = 0; i < st.getData().size(); i += 5) {
            if (st.getData().get(i + 3) == 2 && st.getData().get(i + 4) == 1) {
                sawParamDecl = true;
                break;
            }
        }
        assertThat(sawParamDecl).isTrue();
    }
}
