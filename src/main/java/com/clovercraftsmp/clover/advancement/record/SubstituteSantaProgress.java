package com.clovercraftsmp.clover.advancement.record;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public record SubstituteSantaProgress(Set<UUID> diamondRecipients, int cookiesEaten, int milkDrunk) {
    public static final SubstituteSantaProgress EMPTY = new SubstituteSantaProgress(Set.of(), 0, 0);

    public static final Codec<SubstituteSantaProgress> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC_SET.optionalFieldOf("diamond_recipients", Set.of()).forGetter(SubstituteSantaProgress::diamondRecipients),
            Codec.INT.optionalFieldOf("cookies_eaten", 0).forGetter(SubstituteSantaProgress::cookiesEaten),
            Codec.INT.optionalFieldOf("milk_drunk", 0).forGetter(SubstituteSantaProgress::milkDrunk)
    ).apply(i, SubstituteSantaProgress::new));

    public SubstituteSantaProgress withPlayer(UUID player) {
        Set<UUID> copy = new HashSet<>(diamondRecipients);
        copy.add(player);
        return new SubstituteSantaProgress(
                copy,
                cookiesEaten,
                milkDrunk
        );
    }

    public SubstituteSantaProgress withCookieEaten() {
        return new SubstituteSantaProgress(
                diamondRecipients,
                cookiesEaten + 1,
                milkDrunk
        );
    }

    public SubstituteSantaProgress withMilkDrunk() {
        return new SubstituteSantaProgress(
                diamondRecipients,
                cookiesEaten,
                milkDrunk + 1
        );
    }
}
