package com.clovercraftsmp.clover.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.util.AdvancementUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Optional;

public enum WinterGoal {
    LET_IT_SNOW("let_it_snow", "Let it snow!", "Watch snow fall through a window in a biome where snow collects.", Items.GLASS),
    WINTER_WONDERLAND("winter_wonderland", "Winter Wonderland", "Stay outside while it's snowing for 5 minutes straight in a biome where snow collects.", Items.BLUE_ICE),
    BLUE_CHRISTMAS("blue_christmas", "Blue Christmas", "Sprint across 500 blocks of blue ice.", Items.BLUE_ICE, true),
    SNOWED_IN("snowed_in", "Snowed In", "Sleep in a bed while it's snowing outside in a biome where snow collects.", Items.SNOW_BLOCK),
    ITS_COLD_OUTSIDE("its_cold_outside", "Baby It's Cold Outside", "Stay inside a building in a biome where snow collects for 10 minutes straight.", Items.PACKED_ICE),
    LET_IT_GO("let_it_go", "Let It Go", "Take freezing damage and then stand within 5 blocks of a lit campfire.", Items.POWDER_SNOW_BUCKET),
    SILENT_NIGHT("silent_night", "Silent Night", "Stay awake for an entire night without hearing a hostile mob.", Items.LIGHT_GRAY_WOOL, true),
    CHRISTMAS_TREE("christmas_tree", "O Christmas Tree", "Grow a spruce tree using bone meal, place a block of glowstone on top, and then place 10 lanterns within 8 blocks of the base of the tree.", Items.SPRUCE_SAPLING),
    DECK_HALLS("deck_halls", "Deck the Halls", "Place 12 red candles and 12 green candles, light all of them with flint and steel, and place 4 sweet berry bushes.", Items.SWEET_BERRIES),
    ROCKING_AROUND_TREE("rocking_around_tree", "Rockin' Around the Christmas Tree", "Place a music disc in a jukebox within 10 blocks of a spruce tree with 3+ other players nearby.", Items.JUKEBOX),
    ELF_ON_THE_SHELF("elf_on_the_shelf", "Elf on the Shelf", "Let a copper golem oxidize until it becomes a statue, then place it on top of a shelf, and finally fill the shelf with 3 items.", Items.OXIDIZED_COPPER_GOLEM_STATUE),
    UP_ON_HOUSETOP("up_on_housetop", "Up on the Housetop", "Fall off of a stair, fall at least 5 blocks, and land within 3 blocks of a campfire.", Items.DARK_OAK_PLANKS, true),
    JINGLE_BELL_ROCK("jingle_bell_rock", "Jingle Bell Rock", "Punch a bell-sound (gold block) note block 25 times.", Items.NOTE_BLOCK),
    JINGLE_BELLS("jingle_bells", "Jingle Bells", "Ring a bell 100 times within 32 blocks of 5+ other players.", Items.BELL),
    CAMPFIRE_SONG_SONG("campfire_song_song", "The campfire song song", "Stand within 5 blocks of a lit campfire and within 16 blocks of 2+ other players for 1 minute.", Items.CAMPFIRE),
    UNDER_MISTLETOE("under_mistletoe", "Under the Mistletoe", "Stand under glow berries (on a cave vine) within 2 blocks of another player also standing under glow berries, then look longingly at one another.", Items.GLOW_BERRIES, true),
    FROSTY_THE_SNOWMAN("frosty_the_snowman", "Frosty the Snowman", "Shear the pumpkin off a snow golem named Frosty.", Items.CARVED_PUMPKIN),
    PUPPY("puppy", "A Puppy for Christmas", "Name your puppy and feed it a golden dandelion.", Items.WOLF_SPAWN_EGG),
    SANTA_BABY("santa_baby", "Santa Baby", "Use a golden dandelion on a baby snow fox named 'Santa'.", Items.FOX_SPAWN_EGG),
    HIPPOPOTAMUS("hippopotamus", "I Want a Hippopotamus for Christmas (but I'll settle for a sniffer)", "Use a golden dandelion on a snifflet.", Items.MOSS_BLOCK),
    TWELVE_DAYS("twelve_days", "The Twelve Days of Christmas", "Have a chicken on leaves plus at least 3 more chickens within 8 blocks of you, and hold exactly 2 turtle eggs in your off-hand and exactly 5 gold ingots in your main hand, all at the same time.", Items.FEATHER, true),
    SLEIGH_RIDE("sleigh_ride", "Sleigh Ride", "Share an ice boat ride with someone to a spot at least 500 blocks from where you started, without leaving the ice.", Items.SPRUCE_BOAT),
    POLAR_EXPRESS("polar_express", "The Polar Express", "Enter a minecart in a biome where snow doesn't collect, exit it in a biome where it *does* collect at least 500 blocks away, then ring a bell.", Items.MINECART),
    RUDOLPH("rudolph", "Rudolph the Red-Nosed Reindeer", "Hold a redstone torch while riding a levitating horse named 'Rudolph'.", Items.REDSTONE_TORCH),
    HERE_COMES_SANTA("here_comes_santa", "Here Comes Santa Claus", "Ride a happy ghast full of passengers above y=150 while someone else is within 64 blocks horizontally and at least 50 blocks below you.", Items.RED_HARNESS, true),
    NAUGHTY("naughty", "Naughty...", "Get attacked by an iron golem.", Items.IRON_BLOCK),
    OR_NICE("or_nice", "...or nice.", "Cure a zombie villager.", Items.EMERALD),
    SUBSTITUTE_SANTA("substitute_santa", "Substitute Santa", "In order: Give a diamond to 10 other players, eat 16 cookies, and drink 3 buckets of milk.", Items.RED_BUNDLE),
    MERRY_CHRISTMAS("merry_christmas", "We Wish You a Merry Christmas...", "Give a netherite ingot to another player.", Items.NETHERITE_INGOT),
    HAPPY_NEW_YEAR("happy_new_year", "...And a Happy New Year!", "Set off a firework rocket with a creeper face design at midnight (+- 1 IRL minute) on any Minecraft day in the Overworld.", Items.FIREWORK_ROCKET, true),
    HAPPY_HOLIDAYS("happy_holidays", "Happy Holidays!", "Complete every other winter advancement!", Items.NETHER_STAR, true);

    public final String id;
    public final String title;
    public final String description;
    public final Item displayIcon;
    public final boolean isChallenge;

    WinterGoal(String id, String title, String description, Item displayIcon) {
        this(id, title, description, displayIcon, false);
    }

    WinterGoal(String id, String title, String description, Item displayIcon, boolean isChallenge) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.displayIcon = displayIcon;
        this.isChallenge = isChallenge;
    }

    public Optional<Identifier> currentId() {
        return Season.WINTER.currentAdvancement(id);
    }

    public void queueUnlock(ServerPlayer player) {
        currentId().filter(id -> AdvancementUtil.canProgress(player, id)).ifPresent(id -> {
            AdvancementUtil.grant(player, id);
            checkAllComplete(player);
        });
    }

    public boolean canProgress(ServerPlayer player) {
        return currentId().map(e -> AdvancementUtil.canProgress(player, e)).orElse(false);
    }

    public boolean isUnlocked(ServerPlayer player) {
        return currentId().map(e -> AdvancementUtil.isUnlocked(player, e)).orElse(false);
    }

    public static void checkAllComplete(ServerPlayer player) {
        if (!HAPPY_HOLIDAYS.canProgress(player)) return;
        for (WinterGoal goal : values()) {
            if (goal != HAPPY_HOLIDAYS && !goal.isUnlocked(player)) return;
        }
        HAPPY_HOLIDAYS.currentId().ifPresent(id -> AdvancementUtil.grant(player, id));
    }
}

//? }