package dev.aozhetov.logolsp.server;

import dev.aozhetov.logolsp.analysis.DocumentRegistry;
import org.eclipse.lsp4j.*;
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

    private void publishDiagnostics(String uri) {
        if (client == null) return;
        client.publishDiagnostics(new PublishDiagnosticsParams(uri, List.of()));
    }
}
