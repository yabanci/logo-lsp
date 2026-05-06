package dev.aozhetov.logolsp.server;

import dev.aozhetov.logolsp.analysis.DocumentRegistry;
import org.eclipse.lsp4j.*;
import org.eclipse.lsp4j.jsonrpc.messages.Either;
import org.eclipse.lsp4j.services.LanguageClient;
import org.eclipse.lsp4j.services.TextDocumentService;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class LogoTextDocumentService implements TextDocumentService {

    private final DocumentRegistry registry;
    private LanguageClient client;

    public LogoTextDocumentService(DocumentRegistry registry) {
        this.registry = registry;
    }

    public void connect(LanguageClient client) { this.client = client; }

    @Override
    public void didOpen(DidOpenTextDocumentParams params) {
        var d = registry.open(params.getTextDocument().getUri(), params.getTextDocument().getText());
        publishDiagnostics(d.uri());
    }

    @Override
    public void didChange(DidChangeTextDocumentParams params) {
        if (params.getContentChanges().isEmpty()) return;
        String text = params.getContentChanges().get(params.getContentChanges().size() - 1).getText();
        var d = registry.update(params.getTextDocument().getUri(), text);
        publishDiagnostics(d.uri());
    }

    @Override
    public void didClose(DidCloseTextDocumentParams params) {
        registry.close(params.getTextDocument().getUri());
    }

    @Override
    public void didSave(DidSaveTextDocumentParams params) { /* no-op */ }

    @Override
    public CompletableFuture<SemanticTokens> semanticTokensFull(SemanticTokensParams params) {
        return CompletableFuture.supplyAsync(() ->
                registry.get(params.getTextDocument().getUri())
                        .map(dev.aozhetov.logolsp.features.SemanticTokensProvider::compute)
                        .orElseGet(() -> new SemanticTokens(List.of())));
    }

    @Override
    public CompletableFuture<Hover> hover(HoverParams params) {
        return CompletableFuture.supplyAsync(() -> {
            var doc = registry.get(params.getTextDocument().getUri()).orElse(null);
            if (doc == null) return null;
            int offset = doc.positions().toOffset(params.getPosition());
            return dev.aozhetov.logolsp.features.HoverProvider.hover(doc, offset);
        });
    }

    @Override
    public CompletableFuture<Either<List<? extends Location>, List<? extends LocationLink>>>
            definition(DefinitionParams params) {
        return CompletableFuture.supplyAsync(() -> {
            var doc = registry.get(params.getTextDocument().getUri()).orElse(null);
            if (doc == null) return Either.forLeft(List.of());
            int offset = doc.positions().toOffset(params.getPosition());
            var locs = dev.aozhetov.logolsp.features.DefinitionProvider.resolve(doc, offset);
            return Either.forLeft(locs);
        });
    }

    private void publishDiagnostics(String uri) {
        if (client == null) return;
        var doc = registry.get(uri).orElse(null);
        if (doc == null) return;
        var diags = dev.aozhetov.logolsp.features.DiagnosticsProvider.compute(doc);
        client.publishDiagnostics(new PublishDiagnosticsParams(uri, diags));
    }
}
