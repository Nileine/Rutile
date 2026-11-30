package dev.metallurgists.rutile.api.composition.element;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;

@Getter
public class Isotope {
    public static final Codec<Isotope> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("mass").forGetter(Isotope::getMass),
            Codec.doubleRange(0.0, 1.0).fieldOf("fraction").forGetter(Isotope::getFraction)
    ).apply(instance, Isotope::new));

    private final double mass;
    private final double fraction;

    public Isotope(double mass, double fraction) {
        this.mass = mass;
        this.fraction = fraction;
    }
}
