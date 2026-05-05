package dev.aozhetov.logolsp;

import dev.aozhetov.logolsp.server.LogoLanguageServer;
import org.eclipse.lsp4j.jsonrpc.Launcher;
import org.eclipse.lsp4j.services.LanguageClient;

public final class Main {
    public static void main(String[] args) throws Exception {
        LogoLanguageServer server = new LogoLanguageServer();
        Launcher<LanguageClient> launcher = Launcher.createLauncher(
                server, LanguageClient.class, System.in, System.out);
        server.connect(launcher.getRemoteProxy());
        launcher.startListening().get();
    }
}
