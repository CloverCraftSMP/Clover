package com.clovercraftsmp.clover.advancement;

import com.clovercraftsmp.clover.util.AdvancementUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public enum WinterGoal {
    LET_IT_SNOW("let_it_snow"),
    WINTER_WONDERLAND("winter_wonderland"),
    BLUE_CHRISTMAS("blue_christmas"),
    SNOWED_IN("snowed_in"),
    ITS_COLD_OUTSIDE("its_cold_outside"),
    LET_IT_GO("let_it_go"),
    SILENT_NIGHT("silent_night"),
    CHRISTMAS_TREE("christmas_tree"),
    DECK_HALLS("deck_halls"),
    ROCKING_AROUND_TREE("rocking_around_tree"),
    ELF_ON_THE_SHELF("elf_on_the_shelf"),
    UP_ON_HOUSETOP("up_on_housetop"),
    JINGLE_BELL_ROCK("jingle_bell_rock"),
    JINGLE_BELLS("jingle_bells"),
    CAMPFIRE_SONG_SONG("campfire_song_song"),
    UNDER_MISTLETOE("under_mistletoe"),
    FROSTY_THE_SNOWMAN("frosty_the_snowman"),
    PUPPY("puppy"),
    SANTA_BABY("santa_baby"),
    HIPPOPOTAMUS("hippopotamus"),
    TWELVE_DAYS("twelve_days"),
    SLEIGH_RIDE("sleigh_ride"),
    POLAR_EXPRESS("polar_express"),
    RUDOLPH("rudolph"),
    HERE_COMES_SANTA("here_comes_santa"),
    NAUGHTY("naughty"),
    OR_NICE("or_nice"),
    SUBSTITUTE_SANTA("substitute_santa"),
    MERRY_CHRISTMAS("merry_christmas"),
    HAPPY_NEW_YEAR("happy_new_year");

    public final String id;
    WinterGoal(String id) { this.id = id; }

    public Optional<Identifier> currentId() {
        return Season.WINTER.currentAdvancement(id);
    }

    public void queueUnlock(ServerPlayer player) {
        currentId().filter(id -> AdvancementUtil.canProgress(player, id)).ifPresent(id -> AdvancementUtil.grant(player, id));
    }

    public boolean canProgress(ServerPlayer player) {
        return currentId().map(e -> AdvancementUtil.canProgress(player, e)).orElse(false);
    }
}
