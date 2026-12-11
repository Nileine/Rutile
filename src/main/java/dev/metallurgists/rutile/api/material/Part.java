package dev.metallurgists.rutile.api.material;

public record Part(String name, PartType type) {

    public static Part item(String name) {
        return new Part(name, PartType.ITEM);
    }

    public static Part block(String name) {
        return new Part(name, PartType.BLOCK);
    }

    public static Part fluid(String name) {
        return new Part(name, PartType.FLUID);
    }
}
