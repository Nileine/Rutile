package dev.metallurgists.rutile.compat.kubejs.registry;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.util.KubeResourceLocation;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.metallurgists.rutile.api.composition.element.Isotope;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class KubeElementBuilder implements KubeEvent {
    @Getter
    private final LinkedList<Builder> builders = new LinkedList<>();

    public Builder create(KubeResourceLocation id, String symbol, int color, double mass) {
        Builder builder = new Builder(new Basis(id.wrapped(), symbol, correctColor(color), mass, 0));
        this.builders.add(builder);
        return builder;
    }

    public Builder create(KubeResourceLocation id, String symbol, int color, double mass, int oxidation) {
        Builder builder = new Builder(new Basis(id.wrapped(), symbol, correctColor(color), mass, oxidation));
        this.builders.add(builder);
        return builder;
    }

    private static int correctColor(int color) {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    public record Basis(ResourceLocation id, String symbol, int color, double mass, int oxidation) {}

    public static class Builder {
        private final List<Isotope> isotopes = new ArrayList<>();
        private int oxidation;
        private final Basis basis;

        public Builder(Basis basis) {
            this.basis = basis;
            this.oxidation = basis.oxidation();
        }

        public Builder oxidation(int oxidation) {
            this.oxidation = oxidation;
            return this;
        }

        public Builder isotope(double mass, double fraction) {
            this.isotopes.add(new Isotope(mass, fraction));
            return this;
        }

        public Builder isotope(Isotope isotope) {
            this.isotopes.add(isotope);
            return this;
        }

        public Builder isotopes(List<Isotope> isotopes) {
            this.isotopes.clear();
            this.isotopes.addAll(isotopes);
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

        @HideFromJS
        public int getOxidation() {
            return this.oxidation;
        }
    }

}
