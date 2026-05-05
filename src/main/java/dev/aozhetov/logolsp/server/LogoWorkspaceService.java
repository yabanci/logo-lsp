package dev.aozhetov.logolsp.server;

import org.eclipse.lsp4j.DidChangeConfigurationParams;
import org.eclipse.lsp4j.DidChangeWatchedFilesParams;
import org.eclipse.lsp4j.services.WorkspaceService;

public final class LogoWorkspaceService implements WorkspaceService {
    @Override public void didChangeConfiguration(DidChangeConfigurationParams p) {}
    @Override public void didChangeWatchedFiles(DidChangeWatchedFilesParams p) {}
}
