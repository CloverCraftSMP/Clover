package com.clovercraftsmp.clover.datagen.providers;

//? if >= 26.1 {

import com.clovercraftsmp.clover.advancement.Season;
import com.clovercraftsmp.clover.advancement.WinterGoal;
import com.clovercraftsmp.clover.util.AdvancementUtil;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.*;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class CloverAdvancementProvider extends FabricAdvancementProvider {
    public CloverAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
        generateWinter2026Advancements(consumer);
    }

    private void generateWinter2026Advancements(Consumer<AdvancementHolder> consumer) {
        int year = 2026;

        AdvancementHolder winter = seasonRoot(consumer, Season.WINTER, year, Items.SNOWBALL,
                "Winter Season " + year, "The " + year + " winter holidays on CloverCraft.",
                Identifier.withDefaultNamespace("block/snow"));

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.HAPPY_HOLIDAYS);

        Chain weather = new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.LET_IT_SNOW).then(WinterGoal.WINTER_WONDERLAND);

        new Chain(consumer, Season.WINTER, year, weather.last())
                .then(WinterGoal.BLUE_CHRISTMAS);

        weather.then(WinterGoal.SNOWED_IN)
                .then(WinterGoal.ITS_COLD_OUTSIDE)
                .then(WinterGoal.LET_IT_GO)
                .then(WinterGoal.SILENT_NIGHT);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.CHRISTMAS_TREE)
                .then(WinterGoal.DECK_HALLS)
                .then(WinterGoal.ROCKING_AROUND_TREE)
                .then(WinterGoal.ELF_ON_THE_SHELF)
                .then(WinterGoal.UP_ON_HOUSETOP);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.JINGLE_BELL_ROCK)
                .then(WinterGoal.JINGLE_BELLS)
                .then(WinterGoal.CAMPFIRE_SONG_SONG)
                .then(WinterGoal.UNDER_MISTLETOE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.FROSTY_THE_SNOWMAN)
                .then(WinterGoal.PUPPY)
                .then(WinterGoal.SANTA_BABY)
                .then(WinterGoal.HIPPOPOTAMUS)
                .then(WinterGoal.TWELVE_DAYS);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.SLEIGH_RIDE)
                .then(WinterGoal.POLAR_EXPRESS)
                .then(WinterGoal.RUDOLPH)
                .then(WinterGoal.HERE_COMES_SANTA);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.NAUGHTY)
                .then(WinterGoal.OR_NICE)
                .then(WinterGoal.SUBSTITUTE_SANTA)
                .then(WinterGoal.MERRY_CHRISTMAS)
                .then(WinterGoal.HAPPY_NEW_YEAR);
    }

    private static AdvancementHolder seasonRoot(
            Consumer<AdvancementHolder> output, Season season, int year,
            ItemLike icon, String title, String description, Identifier background
    ) {
        Identifier id = season.root(year);
        return Advancement.Builder.advancement()
                .display(
                        icon,
                        text(id, "title", title),
                        text(id, "description", description),
                        background,
                        AdvancementType.TASK,
                        true,
                        false,
                        false)
                .addCriterion(AdvancementUtil.GRANTED, impossible())
                .save(output, id.toString());
    }

    private static Criterion<ImpossibleTrigger.TriggerInstance> impossible() {
        return CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance());
    }

    private static AdvancementHolder seasonal(
            Consumer<AdvancementHolder> output, AdvancementHolder parent, Identifier id,
            ItemLike icon, String title, String description,
            AdvancementType type, @Nullable AdvancementRewards.Builder rewards
    ) {
        Advancement.Builder builder = Advancement.Builder.advancement()
                .parent(parent)
                .display(
                        icon,
                        text(id, "title", title),
                        text(id, "description", description),
                        null,
                        type,
                        true, true,
                        false)
                .addCriterion(AdvancementUtil.GRANTED, impossible());

        if (rewards != null) builder.rewards(rewards);
        return builder.save(output, id.toString());
    }

    private static Component text(Identifier id, String part, String fallback) {
        String key = "advancements." + id.getNamespace() + "." + id.getPath().replace('/','.') + "." + part;
        return Component.translatableWithFallback(key, fallback);
    }

    private final class Chain {
        private final Consumer<AdvancementHolder> out;
        private final Season season;
        private final int year;
        private AdvancementHolder last;

        Chain(Consumer<AdvancementHolder> out, Season season, int year, AdvancementHolder root) {
            this.out = out; this.season = season; this.year = year; this.last = root;
        }

        Chain then(WinterGoal goal) {
            last = seasonal(
                    out,
                    last,
                    season.advancement(year, goal.id),
                    goal.displayIcon,
                    goal.title,
                    goal.description,
                    goal.isChallenge ? AdvancementType.CHALLENGE : AdvancementType.TASK,
                    goal.isChallenge ?
                            AdvancementRewards.Builder.loot(
                                    CloverAdvancementLootProvider.iouKey(Season.WINTER.advancement(year, goal.id))
                            )
                            : null
            );
            return this;
        }

        AdvancementHolder last() { return last; }
    }
}

//? }