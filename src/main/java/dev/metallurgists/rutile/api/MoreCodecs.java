package dev.metallurgists.rutile.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public final class MoreCodecs {
    private MoreCodecs() {}

    public static Codec<Double> POSITIVE_DOUBLE = Codec.DOUBLE.validate((d) -> d.compareTo(1d) >= 0 && d.compareTo(Double.MAX_VALUE) <= 0 ? DataResult.success(d) : DataResult.error(() -> "Value must be positive: " + d));
}
