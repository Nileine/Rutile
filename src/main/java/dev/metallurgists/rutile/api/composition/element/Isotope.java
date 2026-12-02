package dev.metallurgists.rutile.api.composition.element;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.metallurgists.rutile.api.MoreCodecs;
import dev.metallurgists.rutile.util.StringFormatUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public record Isotope(double mass, double fraction) {
    public static final Codec<Isotope> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MoreCodecs.POSITIVE_DOUBLE.fieldOf("mass").forGetter(Isotope::mass),
            Codec.doubleRange(0.0, 1.0).fieldOf("fraction").forGetter(Isotope::fraction)
    ).apply(instance, Isotope::new));

    public static final double ISOTOPE_TOLERANCE = 1e-3;

    public static String validateIsotopes(List<Isotope> isotopes) {
        if (isotopes.isEmpty())
            return "Isotope list cannot be empty";
        double sum = isotopes.stream().mapToDouble(Isotope::fraction).sum();
        if (Math.abs(sum - 1.0) > ISOTOPE_TOLERANCE)
            return "Isotope fractions must sum to 1, currently " + sum;
        return null;
    }

    public static void appendIsotopeTooltips(Consumer<Component> toolTip, List<ElementStack> composition) {
        for (ElementStack stack : composition) {
            if (stack.getIsotopes() == null) continue;
            for (Isotope isotope : stack.getIsotopes()) {
                MutableComponent name = Component.literal("  ")
                        .append(StringFormatUtil.toSmallUpNumbers(
                                String.valueOf((int) Math.round(isotope.mass()))))
                        .append(stack.getElement().getSymbol());
                String percent = String.format(Locale.ROOT, " %.2f%%", isotope.fraction() * 100.0);
                toolTip.accept(name.append(Component.literal(percent).withStyle(ChatFormatting.YELLOW)));
            }
        }
    }
}
