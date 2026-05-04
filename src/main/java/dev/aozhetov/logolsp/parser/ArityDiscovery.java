package dev.aozhetov.logolsp.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ArityDiscovery {
    private ArityDiscovery() {}

    public static ArityMap scan(List<Token> tokens) {
        Map<String, Integer> procs = new HashMap<>();
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            if (t.type() != TokenType.TO) continue;
            int j = i + 1;
            while (j < tokens.size() && tokens.get(j).type() == TokenType.NEWLINE) j++;
            if (j >= tokens.size() || tokens.get(j).type() != TokenType.WORD) continue;
            String name = tokens.get(j).text().toLowerCase(Locale.ROOT);
            j++;
            int paramCount = 0;
            while (j < tokens.size() && tokens.get(j).type() == TokenType.VARIABLE) {
                paramCount++;
                j++;
            }
            procs.put(name, paramCount);
        }
        return new ArityMap(procs);
    }
}
