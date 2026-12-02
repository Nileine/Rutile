package dev.metallurgists.rutile.compat.kubejs.registry;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.util.KubeResourceLocation;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.metallurgists.rutile.api.composition.element.Isotope;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedList;
import java.util.List;

public class KubeElementBuilder implements KubeEvent {
    @Getter
    private final LinkedList<Builder> builders = new LinkedList<>();

    public Builder create(KubeResourceLocation id, String symbol, int color, double mass) {
        Builder builder = new Builder(new Basis(id.wrapped(), symbol, correctColor(color), mass));
        this.builders.add(builder);
        return builder;
    }

    private static int correctColor(int color) {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    public record Basis(ResourceLocation id, String symbol, int color, double mass) {}

    public static class Builder {
        private transient List<Isotope> isotopes;
        private transient final Basis basis;

        public Builder(Basis basis) {
            this.basis = basis;
        }

        public Builder isotope(Basis basis, Isotope isotope) {
            this.isotopes.add(isotope);
            return this;
        }

        @HideFromJS
        public Basis getBasis() {
            return this.basis;
        }

        @HideFromJS
        public List<Isotope> getIsotopes() {
            return this.isotopes;
        }
    }

}
