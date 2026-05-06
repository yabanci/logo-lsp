package dev.aozhetov.logolsp.server;

import dev.aozhetov.logolsp.analysis.DocumentRegistry;
import org.eclipse.lsp4j.*;
import org.eclipse.lsp4j.services.LanguageClient;
import org.eclipse.lsp4j.services.LanguageClientAware;
import org.eclipse.lsp4j.services.LanguageServer;
import org.eclipse.lsp4j.services.TextDocumentService;
import org.eclipse.lsp4j.services.WorkspaceService;

import java.util.concurrent.CompletableFuture;

public final class LogoLanguageServer implements LanguageServer, LanguageClientAware {

    private final DocumentRegistry registry = new DocumentRegistry();
    private final LogoTextDocumentService text = new LogoTextDocumentService(registry);
    private final LogoWorkspaceService workspace = new LogoWorkspaceService();

    public DocumentRegistry registry() { return registry; }

    @Override
    public CompletableFuture<InitializeResult> initialize(InitializeParams params) {
        ServerCapabilities cap = new ServerCapabilities();
        cap.setTextDocumentSync(TextDocumentSyncKind.Full);

        SemanticTokensWithRegistrationOptions stOpts = new SemanticTokensWithRegistrationOptions();
        stOpts.setLegend(dev.aozhetov.logolsp.features.SemanticTokensProvider.legend());
        stOpts.setFull(true);
        cap.setSemanticTokensProvider(stOpts);
        cap.setDefinitionProvider(true);
        cap.setHoverProvider(true);

        InitializeResult res = new InitializeResult(cap, new ServerInfo("logo-lsp", "0.1.0"));
        return CompletableFuture.completedFuture(res);
    }

    @Override public CompletableFuture<Object> shutdown() { return CompletableFuture.completedFuture(null); }
    @Override public void exit() { System.exit(0); }
    @Override public TextDocumentService getTextDocumentService() { return text; }
    @Override public WorkspaceService getWorkspaceService() { return workspace; }

    @Override
    public void connect(LanguageClient client) { text.connect(client); }
}
