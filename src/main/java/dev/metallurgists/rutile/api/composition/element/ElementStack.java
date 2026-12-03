package dev.metallurgists.rutile.api.composition.element;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.metallurgists.rutile.RutileClient;
import dev.metallurgists.rutile.api.MoreCodecs;
import dev.metallurgists.rutile.api.composition.IComposable;
import dev.metallurgists.rutile.config.RutileConfig;
import dev.metallurgists.rutile.registry.RutileRegistries;
import dev.metallurgists.rutile.util.StringFormatUtil;
import lombok.Getter;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.TooltipFlag;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.List;
import java.util.Objects;

public class ElementStack implements IComposable {
    @Getter
    private final Element element;
    @Getter
    private final int amount;
    @Getter
    private final double mass;
	@Getter
	private final int oxidation;
	@Getter
    private final List<Isotope> isotopes;

    public ElementStack(Element element, int amount, double mass, int oxidation, List<Isotope> isotopes) {
        this.element = element;
        this.amount = amount;
        this.mass = mass == -1 ? element.getMass() : mass;
		this.oxidation = oxidation;
		this.isotopes = isotopes == null || isotopes.isEmpty() ? List.of() : List.copyOf(isotopes);
    }

    public static final ElementStack NULL = new ElementStack(Element.NULL, 1);
	
    public static final Codec<ElementStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RutileRegistries.ELEMENTS_REGISTRY.byNameCodec().fieldOf("id").forGetter(ElementStack::getElement),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("amount", 1).forGetter(ElementStack::getAmount),
            MoreCodecs.POSITIVE_DOUBLE.optionalFieldOf("mass").forGetter(es -> es.getMass() == es.getElement().getMass() ? Optional.empty() : Optional.of(es.getMass())),
            Codec.INT.optionalFieldOf("oxidation").forGetter(es -> es.getOxidation() == es.getElement().getOxidation() ? Optional.empty() : Optional.of(es.getOxidation())),
            Isotope.CODEC.listOf().optionalFieldOf("isotopes").forGetter(es -> es.getIsotopes().isEmpty() ? Optional.empty() : Optional.of(es.getIsotopes()))
        ).apply(instance, (el, am, ma, ox, iso) -> new ElementStack(el, am, ma.orElse(el.getMass()), ox.orElse(el.getOxidation()), iso.orElse(el.getIsotopes()))));
	
	//What is this for?
	public static final Codec<ElementStack> SINGLE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
		RutileRegistries.ELEMENTS_REGISTRY.byNameCodec().fieldOf("id").forGetter(ElementStack::getElement)
    ).apply(instance, ElementStack::new));

    public ElementStack(ElementLike element, int amount, double mass) {
        this(element.asElement(), amount, mass, element.asElement().getOxidation(), element.asElement().getIsotopes());
    }

    public ElementStack(Element element, int amount, double mass) {
        this(element.asElement(), amount, mass, element.getOxidation(), element.getIsotopes());
    }

    public ElementStack(ElementLike element, int amount) {
        this(element.asElement(), amount, element.asElement().getMass(), element.asElement().getOxidation(), element.asElement().getIsotopes());
    }

    public ElementStack(ElementLike element) {
        this(element.asElement(), 1, element.asElement().getMass(), element.asElement().getOxidation(), element.asElement().getIsotopes());
    }

    public static ElementStack of(Element element) {
        return new ElementStack(element, 1, element.getMass(), element.getOxidation(), element.getIsotopes());
    }

    public static ElementStack of(Element element, int amount) {
        return new ElementStack(element, amount, element.getMass(), element.getOxidation(), element.getIsotopes());
    }

    public static ElementStack of(Element element, double mass, int amount) {
        return new ElementStack(element, amount, mass, element.getOxidation(), element.getIsotopes());
    }

    public ResourceLocation getId() {
        Element element = getElement();
        return element != null ? element.getId() : Element.NULL.getId();
    }

    public int getColor() {
        Element element = getElement();
        return element != null ? element.getColor() : 0xFFFFFFFF;
    }

    public ElementStack copy() {
        return new ElementStack(this.element, this.amount, this.mass, this.oxidation, this.isotopes);
    }

    public ElementStack copyWithAmount(int amount) {
        return amount == this.amount ? this : new ElementStack(this.element, amount, this.mass, this.oxidation, this.isotopes);
    }

    public ElementStack grow(int amount) {
        return this.copyWithAmount(this.amount + amount);
    }

    public ElementStack shrink(int amount) {
        return this.copyWithAmount(Math.max(0, this.amount - amount));
    }

    public ElementStack copyWithElement(ElementLike element) {
        Element el = element.asElement();
        return new ElementStack(el, this.amount, this.mass, this.oxidation, this.isotopes.isEmpty() ? el.getIsotopes() : this.isotopes);
    }

    public ElementStack copyWithOxidation(int oxidation) {
        return oxidation == this.oxidation ? this : new ElementStack(this.element, this.amount, this.mass, oxidation, this.isotopes);
    }

    public ElementStack copyWithIsotopes(List<Isotope> isotopes) {
        return new ElementStack(this.element, this.amount, this.mass, this.oxidation, isotopes);
    }

    public LangBuilder getDisplay() {
        LangBuilder builder = RutileClient.getLang();

        String massPrefix = getMass() != getElement().getMass()
                ? StringFormatUtil.toSmallUpNumbers(String.valueOf(Math.round(getMass())))
                : "";
        String symbol = getElement().getSymbol();
        String charge = oxidation != 0
                ? StringFormatUtil.toSuperscriptCharge(oxidation)
                : "";
        String amountPart = amount > 1
                ? StringFormatUtil.toSmallDownNumbers(String.valueOf(amount))
                : "";

        MutableComponent elementComp = Component.literal(massPrefix + symbol + charge + amountPart);
        if (RutileConfig.getClient().elementColorForTooltip.get()) {
            elementComp = elementComp.setStyle(Style.EMPTY.withColor(this.getColor()));
        }
        builder.add(elementComp);
        return builder;
    }
	
	@Override
	public HashMap<ElementStack, Integer> getContainedElements() {
		return new HashMap<>(Map.of(this.copyWithAmount(1), this.getAmount()));
	}

    @Override
    public JsonObject toJson() {
		return serialize(CODEC, this);
    }

    public boolean isNull() {
        return this == NULL;
    }

    public boolean isEmpty() {
        return this.amount <= 0;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ElementStack stack
                && this.amount == stack.getAmount()
                && this.mass == stack.getMass()
			    && this.oxidation == stack.getOxidation()
                && Objects.equals(this.isotopes, stack.getIsotopes())
                && this.element.equals(stack.getElement());
    }

    @Override
    public String toString() {
        return this.element.getSymbol() + " x" + this.amount;
    }

    public void getTooltip(Consumer<Component> tooltip, TooltipFlag flag) {
        boolean advanced = flag.isAdvanced();
        if (advanced) {
            tooltip.accept((Component.literal(getId().toString())).withStyle(ChatFormatting.DARK_GRAY));
        }
        double mass = getMass() * getAmount();
        String displayedMass = (advanced || !RutileConfig.getClient().roundMass.get()) ? "" + mass : StringFormatUtil.DECIMAL_FORMAT.format(mass);
        tooltip.accept((Component.literal(displayedMass + "amu")).withStyle(ChatFormatting.YELLOW));
    }
}
