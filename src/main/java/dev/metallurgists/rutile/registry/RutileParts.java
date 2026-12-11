package dev.metallurgists.rutile.registry;

import dev.metallurgists.rutile.api.material.Part;

public final class RutileParts {
    public static final Part BLOCK = Part.block("block");

    public static final Part INGOT = Part.item("ingot");
    public static final Part NUGGET = Part.item("nugget");
    public static final Part PLATE = Part.item("plate");
    public static final Part DUST = Part.item("dust");

    public static final Part MOLTEN = Part.fluid("molten");

    private RutileParts() {}
}
