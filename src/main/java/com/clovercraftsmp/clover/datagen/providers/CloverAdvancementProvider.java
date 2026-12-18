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

        Chain weather = new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.LET_IT_SNOW.id, Items.GLASS, "Let it snow!", "Watch snow fall through a window in a biome where snow collects.")
                .then(WinterGoal.WINTER_WONDERLAND.id, Items.BLUE_ICE, "Winter Wonderland", "Stay outside while it's snowing for 5 minutes straight in a biome where snow collects.");

        new Chain(consumer, Season.WINTER, year, weather.last())
                .then(WinterGoal.BLUE_CHRISTMAS.id, Items.BLUE_ICE, "Blue Christmas", "Sprint across 500 blocks of blue ice.", AdvancementType.CHALLENGE);

        weather.then(WinterGoal.SNOWED_IN.id, Items.SNOW_BLOCK, "Snowed In", "Sleep in a bed while it's snowing outside in a biome where snow collects.")
                .then(WinterGoal.ITS_COLD_OUTSIDE.id, Items.PACKED_ICE, "Baby It's Cold Outside", "Stay inside a building in a biome where snow collects for 10 minutes straight.")
                .then(WinterGoal.LET_IT_GO.id, Items.POWDER_SNOW_BUCKET, "Let It Go", "Take freezing damage and then stand within 5 blocks of a lit campfire.")
                .then(WinterGoal.SILENT_NIGHT.id, Items.LIGHT_GRAY_WOOL, "Silent Night", "Stay awake for an entire night without hearing a hostile mob.", AdvancementType.CHALLENGE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.CHRISTMAS_TREE.id, Items.SPRUCE_SAPLING, "O Christmas Tree", "Grow a spruce tree using bone meal, place a block of glowstone on top, and then place 10 lanterns within 8 blocks of the base of the tree.")
                .then(WinterGoal.DECK_HALLS.id, Items.SWEET_BERRIES, "Deck the Halls", "Place 12 red candles and 12 green candles, light all of them with flint and steel, and place 4 sweet berry bushes.")
                .then(WinterGoal.ROCKING_AROUND_TREE.id, Items.JUKEBOX, "Rockin' Around the Christmas Tree", "Place a music disc in a jukebox within 10 blocks of a spruce tree with 3+ other players nearby.")
                .then(WinterGoal.ELF_ON_THE_SHELF.id, Items.OXIDIZED_COPPER_GOLEM_STATUE, "Elf on the Shelf", "Let a copper golem oxidize until it becomes a statue, then place it on top of a shelf, and finally fill the shelf with 3 items.")
                .then(WinterGoal.UP_ON_HOUSETOP.id, Items.DARK_OAK_PLANKS, "Up on the Housetop", "Fall off of a stair, fall at least 5 blocks, and land within 3 blocks of a campfire.", AdvancementType.CHALLENGE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.JINGLE_BELL_ROCK.id, Items.NOTE_BLOCK, "Jingle Bell Rock", "Punch a bell-sound (gold block) note block 25 times.")
                .then(WinterGoal.JINGLE_BELLS.id, Items.BELL, "Jingle Bells", "Ring a bell 100 times within 32 blocks of 5+ other players.")
                .then(WinterGoal.CAMPFIRE_SONG_SONG.id, Items.CAMPFIRE, "The campfire song song", "Stand within 5 blocks of a lit campfire and within 16 blocks of 2+ other players for 1 minute.")
                .then(WinterGoal.UNDER_MISTLETOE.id, Items.GLOW_BERRIES, "Under the Mistletoe", "Stand under glow berries (on a cave vine) within 2 blocks of another player also standing under glow berries, then look longingly at one another.", AdvancementType.CHALLENGE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.FROSTY_THE_SNOWMAN.id, Items.CARVED_PUMPKIN, "Frosty the Snowman", "Shear the pumpkin off a snow golem named Frosty.")
                .then(WinterGoal.PUPPY.id, Items.WOLF_SPAWN_EGG, "A Puppy for Christmas", "Name your puppy and feed it a golden dandelion.")
                .then(WinterGoal.SANTA_BABY.id, Items.POLAR_BEAR_SPAWN_EGG, "Santa Baby", "Use a golden dandelion on a baby polar bear named 'Santa'.")
                .then(WinterGoal.HIPPOPOTAMUS.id, Items.MOSS_BLOCK, "I Want a Hippopotamus for Christmas (but I'll settle for a sniffer)", "Use a golden dandelion on a snifflet.")
                .then(WinterGoal.TWELVE_DAYS.id, Items.FEATHER, "The Twelve Days of Christmas", "Shoulder a parrot, have at least 3 chickens within 8 blocks of you, and hold exactly 2 turtle eggs in your off-hand and exactly 5 gold ingots in your main hand, all at the same time.", AdvancementType.CHALLENGE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.SLEIGH_RIDE.id, Items.SPRUCE_BOAT, "Sleigh Ride", "Share an ice boat ride with someone to a spot at least 500 blocks from where you started, without leaving the ice.")
                .then(WinterGoal.POLAR_EXPRESS.id, Items.MINECART, "The Polar Express", "Enter a minecart in a biome where snow doesn't collect, exit it in a biome where it *does* collect at least 500 blocks away, then ring a bell.")
                .then(WinterGoal.RUDOLPH.id, Items.REDSTONE_TORCH, "Rudolph the Red-Nosed Reindeer", "Hold a redstone torch while riding a levitating horse named 'Rudolph'.")
                .then(WinterGoal.HERE_COMES_SANTA.id, Items.RED_HARNESS, "Here Comes Santa Claus", "Ride a happy ghast full of passengers above y=150 while someone else is within 64 blocks horizontally and at least 50 blocks below you.", AdvancementType.CHALLENGE);

        new Chain(consumer, Season.WINTER, year, winter)
                .then(WinterGoal.NAUGHTY.id, Items.IRON_BLOCK, "Naughty...", "Get attacked by an iron golem.")
                .then(WinterGoal.OR_NICE.id, Items.EMERALD, "...or nice.", "Cure a zombie villager.")
                .then(WinterGoal.SUBSTITUTE_SANTA.id, Items.RED_BUNDLE, "Substitute Santa", "In one play session, in order: Give a diamond to 10 other players, eat 16 cookies, and drink 3 buckets of milk.")
                .then(WinterGoal.MERRY_CHRISTMAS.id, Items.NETHERITE_INGOT, "We Wish You a Merry Christmas...", "Give a netherite ingot to another player.")
                .then(WinterGoal.HAPPY_NEW_YEAR.id, Items.FIREWORK_ROCKET, "...And a Happy New Year!", "Set off a firework rocket with a creeper face design at midnight (+- 1 IRL minute) on any Minecraft day in the Overworld.", AdvancementType.CHALLENGE);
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

        Chain then(String name, ItemLike icon, String title, String desc) {
            return then(name, icon, title, desc, AdvancementType.TASK);
        }

        Chain then(String name, ItemLike icon, String title, String desc, AdvancementType type) {
            last = seasonal(out, last, season.advancement(year, name), icon, title, desc, type, null);
            return this;
        }

        AdvancementHolder last() { return last; }
    }
}

//? }