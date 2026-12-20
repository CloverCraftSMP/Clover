package com.clovercraftsmp.clover.advancement;

import com.clovercraftsmp.clover.advancement.record.ChristmasTreeProgress;
import com.clovercraftsmp.clover.advancement.record.DeckHallsProgress;
import com.clovercraftsmp.clover.advancement.record.SubstituteSantaProgress;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;

import java.util.Optional;

public class WinterAttachments {
    public static final SeasonalAttachment<SubstituteSantaProgress> SUBSTITUTE_SANTA =
            new SeasonalAttachment<>(Season.WINTER, "substitute_santa", SubstituteSantaProgress.CODEC, SubstituteSantaProgress.EMPTY);

    public static final SeasonalAttachment<ChristmasTreeProgress> CHRISTMAS_TREE =
            new SeasonalAttachment<>(Season.WINTER, "christmas_tree", ChristmasTreeProgress.CODEC, ChristmasTreeProgress.EMPTY);

    public static final SeasonalAttachment<DeckHallsProgress> DECK_HALLS =
            new SeasonalAttachment<>(Season.WINTER, "deck_halls", DeckHallsProgress.CODEC, DeckHallsProgress.EMPTY);

    public static final SeasonalAttachment<Optional<BlockPos>> ELF_SHELF_POS =
            new SeasonalAttachment<>(Season.WINTER, "elf_shelf_pos", BlockPos.CODEC.optionalFieldOf("pos").codec(), Optional.empty());

    public static final SeasonalAttachment<Integer> JINGLE_BELL_COUNTER = counter("jingle_bell_count");
    public static final SeasonalAttachment<Integer> NOTE_BLOCK_PUNCH_COUNTER = counter("jingle_bell_rock_count");
    public static final SeasonalAttachment<Boolean> TOOK_FREEZING_DAMAGE = flag("took_freezing_damage");
    public static final SeasonalAttachment<Boolean> POLAR_EXPRESS_ARRIVED = flag("polar_express_arrived");

    private static SeasonalAttachment<Integer> counter(String name) {
        return new SeasonalAttachment<>(Season.WINTER, name, Codec.INT, 0);
    }

    private static SeasonalAttachment<Boolean> flag(String name) {
        return new SeasonalAttachment<>(Season.WINTER, name, Codec.BOOL, false);
    }

    public static void init() {}
}
