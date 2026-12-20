package com.clovercraftsmp.clover.advancement.record;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record DeckHallsProgress(
        int redCandlesPlaced,
        int redCandlesLit,
        int greenCandlesPlaced,
        int greenCandlesLit,
        int sweetBerryBushesPlaced) {
    public static final DeckHallsProgress EMPTY = new DeckHallsProgress(0, 0, 0, 0, 0);

    public static final Codec<DeckHallsProgress> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("red_candles_placed", 0).forGetter(DeckHallsProgress::redCandlesPlaced),
            Codec.INT.optionalFieldOf("red_candles_lit", 0).forGetter(DeckHallsProgress::redCandlesLit),
            Codec.INT.optionalFieldOf("green_candles_placed", 0).forGetter(DeckHallsProgress::greenCandlesPlaced),
            Codec.INT.optionalFieldOf("green_candles_lit", 0).forGetter(DeckHallsProgress::greenCandlesLit),
            Codec.INT.optionalFieldOf("sweet_berry_bushes_placed", 0).forGetter(DeckHallsProgress::sweetBerryBushesPlaced)
    ).apply(i, DeckHallsProgress::new));

    public DeckHallsProgress withRedPlaced() {
        return new DeckHallsProgress(
                redCandlesPlaced + 1,
                redCandlesLit,
                greenCandlesPlaced,
                greenCandlesLit,
                sweetBerryBushesPlaced
        );
    }

    public DeckHallsProgress withRedLit(int count) {
        return new DeckHallsProgress(
                redCandlesPlaced,
                redCandlesLit + count,
                greenCandlesPlaced,
                greenCandlesLit,
                sweetBerryBushesPlaced
        );
    }

    public DeckHallsProgress withGreenPlaced() {
        return new DeckHallsProgress(
                redCandlesPlaced,
                redCandlesLit,
                greenCandlesPlaced + 1,
                greenCandlesLit,
                sweetBerryBushesPlaced
        );
    }

    public DeckHallsProgress withGreenLit(int count) {
        return new DeckHallsProgress(
                redCandlesPlaced,
                redCandlesLit,
                greenCandlesPlaced,
                greenCandlesLit + count,
                sweetBerryBushesPlaced
        );
    }

    public DeckHallsProgress withBushPlaced() {
        return new DeckHallsProgress(
                redCandlesPlaced,
                redCandlesLit,
                greenCandlesPlaced,
                greenCandlesLit,
                sweetBerryBushesPlaced + 1
        );
    }
}
