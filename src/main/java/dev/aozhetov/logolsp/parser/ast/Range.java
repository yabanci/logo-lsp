package dev.aozhetov.logolsp.parser.ast;

public record Range(int offset, int length) {
    public int endOffset() { return offset + length; }
    public boolean contains(int o) { return o >= offset && o < endOffset(); }

    public static Range of(int offset, int length) { return new Range(offset, length); }

    public static Range span(Range a, Range b) {
        int start = Math.min(a.offset, b.offset);
        int end = Math.max(a.endOffset(), b.endOffset());
        return new Range(start, end - start);
    }
}
