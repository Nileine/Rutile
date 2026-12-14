package dev.metallurgists.rutile.api.material;

public record Part(String name, PartType type, String pattern) {
    public static final String DEFAULT_PATTERN = "%s_%p";

    public Part {
        validatePattern(pattern);
    }

    public Part(String name, PartType type) {
        this(name, type, DEFAULT_PATTERN);
    }

    public static Part item(String name) {
        return new Part(name, PartType.ITEM);
    }

    public static Part block(String name) {
        return new Part(name, PartType.BLOCK);
    }

    public static Part fluid(String name) {
        return new Part(name, PartType.FLUID);
    }

    public Part withPattern(String newPattern) {
        return new Part(name, type, newPattern);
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
