package dev.metallurgists.rutile.api.material;

import java.util.Arrays;
import java.util.stream.Collectors;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import dev.metallurgists.rutile.Rutile;

public final class FluidPart {

    private FluidPart() {}

    public static void register(String id) {
        Rutile.getRegistrate()
            .fluid(id,
                Rutile.id("block/" + id + "_still"),
                Rutile.id("block/" + id + "_flow"))
            .source(BaseFlowingFluid.Source::new)
            .bucket()
            .build()
            .register();
    }
}
