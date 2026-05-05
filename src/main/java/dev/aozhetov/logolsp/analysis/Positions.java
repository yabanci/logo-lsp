package dev.aozhetov.logolsp.analysis;

import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.Range;

import java.util.ArrayList;
import java.util.List;

public final class Positions {
    private final int[] lineStarts;

    public Positions(String source) {
        List<Integer> starts = new ArrayList<>();
        starts.add(0);
        for (int i = 0; i < source.length(); i++) {
            if (source.charAt(i) == '\n') starts.add(i + 1);
        }
        lineStarts = starts.stream().mapToInt(Integer::intValue).toArray();
    }

    public Position toPosition(int offset) {
        int lo = 0, hi = lineStarts.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (lineStarts[mid] <= offset) lo = mid; else hi = mid - 1;
        }
        return new Position(lo, offset - lineStarts[lo]);
    }

    public Range toRange(dev.aozhetov.logolsp.parser.ast.Range r) {
        return new Range(toPosition(r.offset()), toPosition(r.endOffset()));
    }

    public int toOffset(Position p) {
        if (p.getLine() < 0) return 0;
        if (p.getLine() >= lineStarts.length) return lineStarts[lineStarts.length - 1];
        return lineStarts[p.getLine()] + p.getCharacter();
    }
}
