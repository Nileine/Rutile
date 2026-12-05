package dev.metallurgists.rutile.compat.kubejs.wrapper;

import dev.latvian.mods.kubejs.error.KubeRuntimeException;
import dev.latvian.mods.kubejs.script.SourceLine;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Wrapper;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.metallurgists.rutile.api.composition.element.Isotope;

import java.util.List;
import java.util.Map;

public interface IsotopeWrapper {
    @HideFromJS
    static Isotope wrapIsotope(Context cx, Object from) {
        while (from instanceof Wrapper wrapper) {
            from = wrapper.unwrap();
        }

        return switch (from) {
            case Isotope i -> i;
            case Map<?, ?> map -> fromMap(cx, map);
            case List<?> list when list.size() == 2 ->
                    create(cx, toDouble(cx, list.get(0)), toDouble(cx, list.get(1)));
            default -> throw new KubeRuntimeException("Failed to read isotope %s".formatted(from))
                    .source(SourceLine.of(cx));
        };
    }

    static Isotope of(double mass, double fraction) {
        return new Isotope(mass, fraction);
    }

    @HideFromJS
    private static Isotope fromMap(Context cx, Map<?, ?> map) {
        Object mass = map.get("mass");
        Object fraction = map.get("fraction");
        if (mass == null || fraction == null) {
            throw new KubeRuntimeException("Isotope requires both 'mass' and 'fraction'")
                    .source(SourceLine.of(cx));
        }
        return create(cx, toDouble(cx, mass), toDouble(cx, fraction));
    }

    @HideFromJS
    private static Isotope create(Context cx, double mass, double fraction) {
        if (mass <= 0) {
            throw new KubeRuntimeException("Isotope mass must be positive, got %s".formatted(mass))
                    .source(SourceLine.of(cx));
        }
        if (fraction < 0.0 || fraction > 1.0) {
            throw new KubeRuntimeException("Isotope fraction must be between 0 and 1, got %s".formatted(fraction))
                    .source(SourceLine.of(cx));
        }
        return new Isotope(mass, fraction);
    }

    @HideFromJS
    private static double toDouble(Context cx, Object o) {
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        throw new KubeRuntimeException("Expected a number but got %s".formatted(o))
                .source(SourceLine.of(cx));
    }
}