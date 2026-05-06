package dev.aozhetov.logolsp.analysis;

import java.util.Map;
import java.util.Locale;

public final class Builtins {
    private Builtins() {}

    public static final Map<String, Integer> ARITY = Map.<String, Integer>ofEntries(
            Map.entry("fd", 1), Map.entry("forward", 1),
            Map.entry("bk", 1), Map.entry("back", 1),
            Map.entry("rt", 1), Map.entry("right", 1),
            Map.entry("lt", 1), Map.entry("left", 1),
            Map.entry("pu", 0), Map.entry("penup", 0),
            Map.entry("pd", 0), Map.entry("pendown", 0),
            Map.entry("home", 0),
            Map.entry("cs", 0), Map.entry("clearscreen", 0),
            Map.entry("setxy", 2),
            Map.entry("setpencolor", 1),
            Map.entry("setheading", 1),
            Map.entry("ht", 0), Map.entry("hideturtle", 0),
            Map.entry("st", 0), Map.entry("showturtle", 0),
            Map.entry("print", 1), Map.entry("pr", 1),
            Map.entry("not", 1),
            Map.entry("and", 2),
            Map.entry("or", 2)
    );

    public static final Map<String, String> DOCS = Map.<String, String>ofEntries(
            Map.entry("fd", "fd N — move turtle forward by N steps"),
            Map.entry("bk", "bk N — move turtle backward by N steps"),
            Map.entry("rt", "rt DEG — turn right by DEG degrees"),
            Map.entry("lt", "lt DEG — turn left by DEG degrees"),
            Map.entry("pu", "pu — pen up (move without drawing)"),
            Map.entry("pd", "pd — pen down (move with drawing)"),
            Map.entry("home", "home — return turtle to origin"),
            Map.entry("cs", "cs — clear screen"),
            Map.entry("setxy", "setxy X Y — move turtle to absolute coordinates"),
            Map.entry("setpencolor", "setpencolor C — set pen color"),
            Map.entry("setheading", "setheading DEG — set turtle heading"),
            Map.entry("ht", "ht — hide turtle"),
            Map.entry("st", "st — show turtle"),
            Map.entry("print", "print VALUE — print value to output"),
            Map.entry("repeat", "repeat N [ ... ] — repeat block N times"),
            Map.entry("if", "if COND [ ... ] — execute block if COND is true"),
            Map.entry("ifelse", "ifelse COND [ ... ] [ ... ] — branch on COND"),
            Map.entry("make", "make \"NAME VALUE — assign VALUE to global NAME"),
            Map.entry("output", "output VALUE — return VALUE from procedure"),
            Map.entry("stop", "stop — early-return from procedure")
    );

    public static Integer arityFor(String name) {
        return ARITY.get(name.toLowerCase(Locale.ROOT));
    }

    public static String docFor(String name) {
        return DOCS.get(name.toLowerCase(Locale.ROOT));
    }
}
