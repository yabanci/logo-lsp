package dev.aozhetov.logolsp.analysis;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;

public final class DocumentRegistry {
    private final Map<String, Document> docs = new ConcurrentHashMap<>();

    public Document open(String uri, String source) {
        Document d = Document.analyze(uri, source);
        docs.put(uri, d);
        return d;
    }

    public Document update(String uri, String source) {
        return open(uri, source);
    }

    public void close(String uri) { docs.remove(uri); }

    public Optional<Document> get(String uri) { return Optional.ofNullable(docs.get(uri)); }
}
