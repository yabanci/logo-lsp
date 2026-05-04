package dev.aozhetov.logolsp.parser;

import dev.aozhetov.logolsp.analysis.Builtins;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class ArityMap {
    private final Map<String, Integer> userProcs;

    public ArityMap(Map<String, Integer> userProcs) {
        this.userProcs = userProcs;
    }

    public Integer lookup(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        Integer fromUser = userProcs.get(key);
        if (fromUser != null) return fromUser;
        return Builtins.arityFor(key);
    }

    public boolean knows(String name) {
        return lookup(name) != null;
    }

    public Map<String, Integer> userProcs() { return userProcs; }

    public static ArityMap empty() {
        return new ArityMap(new HashMap<>());
    }
}
