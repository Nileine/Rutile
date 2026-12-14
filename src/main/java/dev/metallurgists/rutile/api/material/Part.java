package dev.metallurgists.rutile.api.material;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.Objects;

public final class Part {
    public static final String DEFAULT_PATTERN = "%s_%p";

    private final String name;
    private final ResourceKey<? extends Registry<?>> registryKey;
    private final String pattern;

    public Part(String name, ResourceKey<? extends Registry<?>> registryKey, String pattern) {
        validatePattern(pattern);
        this.name = Objects.requireNonNull(name, "name");
        this.registryKey = Objects.requireNonNull(registryKey, "registryKey");
        this.pattern = pattern;
    }

    public Part(String name, ResourceKey<? extends Registry<?>> registryKey) {
        this(name, registryKey, DEFAULT_PATTERN);
    }

    public static Part item(String name) {
        return new Part(name, Registries.ITEM);
    }

    public static Part block(String name) {
        return new Part(name, Registries.BLOCK);
    }

    public static Part fluid(String name) {
        return new Part(name, Registries.FLUID);
    }

    public String name() {
        return name;
    }

    public ResourceKey<? extends Registry<?>> registryKey() {
        return registryKey;
    }

    public String pattern() {
        return pattern;
    }

    public Part withPattern(String newPattern) {
        return new Part(name, registryKey, newPattern);
    }

    public String idFor(String materialName) {
        return pattern.replace("%s", materialName).replace("%p", name);
    }

    private static void validatePattern(String pattern) {
        if (count(pattern, "%s") != 1 || count(pattern, "%p") > 1) {
            throw new IllegalArgumentException(
                "Part id pattern must contain exactly one %s (material) and a maximum of one %p (part), got: " + pattern);
        }
    }

    private static int count(String text, String token) {
        int n = 0;
        for (int i = text.indexOf(token); i >= 0; i = text.indexOf(token, i + token.length())) {
            n++;
        }
        return n;
    }
}
