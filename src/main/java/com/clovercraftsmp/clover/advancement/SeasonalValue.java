package com.clovercraftsmp.clover.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SeasonalValue<T>(int year, T value) {
    public static <T> Codec<SeasonalValue<T>> codec(Codec<T> valueCodec) {
        return RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("year").forGetter(SeasonalValue::year),
                valueCodec.fieldOf("value").forGetter(SeasonalValue::value)
        ).apply(i, SeasonalValue::new));
    }
}