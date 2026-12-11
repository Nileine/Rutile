package dev.metallurgists.rutile.api.material;

import java.util.Set;

public record PartSet(String name, Set<Part> parts) {

    public PartSet {
        parts = Set.copyOf(parts);
    }

    public static PartSet of(String name, Part... parts) {
        return new PartSet(name, Set.of(parts));
    }
}
