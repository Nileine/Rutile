package dev.metallurgists.rutile.registry;

import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import dev.metallurgists.rutile.Rutile;
import dev.metallurgists.rutile.api.material.Material;
import dev.metallurgists.rutile.api.material.Part;
import dev.metallurgists.rutile.registry.RutileVariables;
import dev.metallurgists.rutile.api.material.FluidPart;

public class RutileMaterials {

    public static final Material COPPER = new Material.Builder(Rutile.id("copper"))
        .setVariable(RutileVariables.HARVEST_TIER, 1)
        .addParts(RutilePartSets.METAL)
        .build();

    public static final Material IRON = new Material.Builder(Rutile.id("iron"))
        .setVariable(RutileVariables.HARVEST_TIER, 1)
        .addParts(RutilePartSets.METAL)
        .build();

    public static final Material GOLD = new Material.Builder(Rutile.id("gold"))
        .setVariable(RutileVariables.HARVEST_TIER, 1)
        .addParts(RutilePartSets.METAL)
        .build();

    public static final List<Material> MATERIALS = List.of(
        COPPER,
        IRON,
        GOLD
    );

    public static void init() {
        registerParts();
    }

    private static void registerParts() {
        for (Material material : MATERIALS) {
            for (Part part : material.parts()) {
                registerPart(material, part);
            }
        }
    }

    private static void registerPart(Material material, Part part) {
        String id = material.partId(part);

        if (part.registryKey().equals(Registries.ITEM)) {
            Rutile.getRegistrate()
                .item(id, Item::new)
                .register();

        } else if (part.registryKey().equals(Registries.BLOCK)) {
            Rutile.getRegistrate()
                .block(id, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.getEntry()))
                .simpleItem()
                .register();

        } else if (part.registryKey().equals(Registries.FLUID)) {
            FluidPart.register(id);

        }
    }
}
