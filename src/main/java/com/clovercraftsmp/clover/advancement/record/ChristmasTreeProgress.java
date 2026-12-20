package com.clovercraftsmp.clover.advancement.record;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

import java.util.Optional;

public record ChristmasTreeProgress(Optional<BlockPos> base, boolean placedStar, int lanternsPlaced) {
    public static final ChristmasTreeProgress EMPTY = new ChristmasTreeProgress(Optional.empty(), false, 0);

    public static final Codec<ChristmasTreeProgress> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockPos.CODEC.optionalFieldOf("base").forGetter(ChristmasTreeProgress::base),
            Codec.BOOL.optionalFieldOf("placed_star", false).forGetter(ChristmasTreeProgress::placedStar),
            Codec.INT.optionalFieldOf("lanterns_placed", 0).forGetter(ChristmasTreeProgress::lanternsPlaced)
    ).apply(i, ChristmasTreeProgress::new));

    public static ChristmasTreeProgress at(BlockPos base) {
        return new ChristmasTreeProgress(Optional.of(base), false, 0);
    }

    public ChristmasTreeProgress withStar() {
        return new ChristmasTreeProgress(base, true, lanternsPlaced);
    }

    public ChristmasTreeProgress withLantern() {
        return new ChristmasTreeProgress(base, placedStar, lanternsPlaced + 1);
    }
}