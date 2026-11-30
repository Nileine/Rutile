package dev.metallurgists.rutile.api.composition;

import dev.metallurgists.rutile.RutileClient;
import dev.metallurgists.rutile.api.data.manager.composition.FluidCompositionManager;
import dev.metallurgists.rutile.api.data.manager.composition.ItemCompositionManager;
import dev.metallurgists.rutile.api.composition.element.ElementStack;
import dev.metallurgists.rutile.api.composition.element.Element;
import dev.metallurgists.rutile.api.composition.element.Isotope;
import dev.metallurgists.rutile.config.RutileConfig;
import dev.metallurgists.rutile.util.StringFormatUtil;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.Locale;

public class CompositionHandler {
    public static void appendItemTooltips(List<Component> toolTip, ItemStack stack, HolderLookup.Provider registries) {
        boolean hasSpecificComposition = itemComposition(toolTip, stack);
        //TODO: Material compositions
        if (!hasSpecificComposition) {
            var fluidHandler = stack.getCapability(Capabilities.FluidHandler.ITEM);
            if (fluidHandler != null && !fluidHandler.getFluidInTank(0).isEmpty()) {
                appendFluidTooltips(fluidHandler.getFluidInTank(0), toolTip::add);
            }
        }
    }

    public static void appendFluidTooltips(FluidStack fluidStack, Consumer<Component> tooltips) {
        fluidComposition(tooltips, fluidStack);
    }

    public static MutableComponent formatSymbol(Element element, int massNumber) {
        MutableComponent comp = Component.literal(StringFormatUtil.toSmallUpNumbers(String.valueOf(massNumber)) + element.getSymbol());
        if (RutileConfig.getClient().elementColorForTooltip.get()) {
            comp.setStyle(Style.EMPTY.withColor(element.getColor()));
        }
        return comp;
    }
    
    public static boolean itemComposition(List<Component> toolTip, ItemStack stack) {
        Composition<?> composition = ItemCompositionManager.getInstance().getComposition(stack.getItem());
        if (composition != null) {
            LangBuilder compositionName = RutileClient.getLang();
            createTooltip(compositionName, composition);
            add(toolTip, compositionName);
            appendIsotopeTooltips(toolTip::add, composition);
            return true;
        }
        return false;
    }

    public static void fluidComposition(Consumer<Component> toolTip, FluidStack stack) {
        Composition<?> composition = FluidCompositionManager.getInstance().getComposition(convertToStill(stack.getFluid()));
        if (composition != null) {
            LangBuilder compositionName = RutileClient.getLang();
            createTooltip(compositionName, composition);
            add(toolTip, compositionName);
            appendIsotopeTooltips(toolTip, composition);
        }
    }

    private static void add(List<Component> toolTip, LangBuilder composition) {
        if (!composition.string().isEmpty()) {
            MutableComponent component = RutileClient.getLang().space().space().space()
                    .add(composition)
                    .component();
            if (!RutileConfig.getClient().elementColorForTooltip.get()) {
                component = component.withStyle(style -> style.withColor(RutileConfig.getClient().tooltipColor.get()));
            }
            if (toolTip.size() < 2)
                toolTip.add(component);
            else
                toolTip.add(1, component);
        }
    }

    private static void add(Consumer<Component> toolTip, LangBuilder composition) {
        if (!composition.string().isEmpty()) {
            MutableComponent component = RutileClient.getLang().space().space().space()
                    .add(composition)
                    .component();
            if (!RutileConfig.getClient().elementColorForTooltip.get()) {
                component = component.withStyle(style -> style.withColor(RutileConfig.getClient().tooltipColor.get()));
            }
            toolTip.accept(component);
        }
    }

    private static void appendIsotopeTooltips(Consumer<Component> toolTip, Composition<?> composition) {
        for (ElementStack stack : composition.getContainedElements().keySet()) {
            if (stack.getIsotopes() == null) continue;
            for (Isotope isotope : stack.getIsotopes()) {
                MutableComponent name = Component.literal("  ")
                        .append(formatSymbol(stack.getElement(), (int) Math.round(isotope.getMass())));
                String percent = String.format(Locale.ROOT, " %.2f%%", isotope.getFraction() * 100.0);
                toolTip.accept(name.append(Component.literal(percent).withStyle(ChatFormatting.YELLOW)));
            }
        }
    }
    
    public static void createTooltip(LangBuilder compositionName, Composition<?> composition) {
        for (SubComposition subComposition : composition.compositions()) {
            compositionName.add(subComposition.getDisplay());
        }
    }

    public static Fluid convertToStill(Fluid fluid) {
        if (fluid == Fluids.FLOWING_WATER)
            return Fluids.WATER;
        if (fluid == Fluids.FLOWING_LAVA)
            return Fluids.LAVA;
        if (fluid instanceof BaseFlowingFluid)
            return ((BaseFlowingFluid) fluid).getSource();
        return fluid;
    }
}
