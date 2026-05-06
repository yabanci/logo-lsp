package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import org.eclipse.lsp4j.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DefinitionTest {

    private List<Location> def(String src, int offset) {
        return DefinitionProvider.resolve(Document.analyze("file:///t.logo", src), offset);
    }

    @Test
    void resolves_user_procedure_call_to_definition() {
        String src = "to square :side end\nsquare 10";
        List<Location> locs = def(src, 20);
        assertThat(locs).hasSize(1);
        assertThat(locs.get(0).getRange().getStart().getCharacter()).isEqualTo(3);
    }

    @Test
    void resolves_parameter_reference_to_parameter_def() {
        String src = "to square :side fd :side end";
        int callRefOffset = src.indexOf(":side", src.indexOf("fd"));
        List<Location> locs = def(src, callRefOffset);
        assertThat(locs).hasSize(1);
        assertThat(locs.get(0).getRange().getStart().getCharacter()).isEqualTo(src.indexOf(":side"));
    }

    @Test
    void resolves_global_variable_reference_to_make_site() {
        String src = "make \"counter 0\nfd :counter";
        int refOffset = src.indexOf(":counter");
        List<Location> locs = def(src, refOffset);
        assertThat(locs).hasSize(1);
        assertThat(locs.get(0).getRange().getStart().getCharacter()).isEqualTo(5);
    }

    @Test
    void returns_empty_for_builtin_call() {
        String src = "fd 100";
        List<Location> locs = def(src, 0);
        assertThat(locs).isEmpty();
    }

    @Test
    void returns_empty_when_offset_is_at_whitespace() {
        String src = "fd 100";
        List<Location> locs = def(src, 2);
        assertThat(locs).isEmpty();
    }
}
