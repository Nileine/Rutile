package dev.metallurgists.rutile.api.material;

import net.minecraft.resources.ResourceLocation;

import dev.metallurgists.rutile.Rutile;

public record VariableKey<T>(ResourceLocation id, Class<T> type, T defaultValue) {

    public static final VariableKey<Integer> HARVEST_TIER =
            new VariableKey<>(Rutile.id("harvest_tier"), Integer.class, 0);
}
