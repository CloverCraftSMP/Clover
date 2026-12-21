package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.advancement.WinterAttachments;
import com.clovercraftsmp.clover.advancement.WinterGoal;
import com.clovercraftsmp.clover.advancement.record.ChristmasTreeProgress;
import com.clovercraftsmp.clover.advancement.record.DeckHallsProgress;
import com.clovercraftsmp.clover.advancement.record.SubstituteSantaProgress;
import com.clovercraftsmp.clover.duck.AdvancementDuck;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

@SuppressWarnings("resource")
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements AdvancementDuck {
    public ServerPlayerMixin(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    // Constants
    @Unique private static final double NEARBY_RANGE = 128d;
    @Unique private static final double WINDOW_RANGE = 24d;
    @Unique private static final int COLD_OUTSIDE_REQUIREMENT = 20 * 60 * 10;
    @Unique private static final int WINTER_WONDERLAND_REQUIREMENT = 20 * 60 * 5;
    @Unique private static final double BLUE_CHRISTMAS_REQUIREMENT = 500.0;
    @Unique private static final int MAX_CHRISTMAS_TREE_DECORATION_DISTANCE = 8;
    @Unique private static final int RED_CANDLES_NEEDED = 12;
    @Unique private static final int GREEN_CANDLES_NEEDED = 12;
    @Unique private static final int SWEET_BERRY_BUSHES_NEEDED = 4;
    @Unique private static final int CAMPFIRE_SONG_REQUIREMENT = 20 * 60;
    @Unique private static final int MISTLETOE_REQUIREMENT = 20 * 2;
    @Unique private static final int SILENT_NIGHT_REQUIREMENT = 10000 - 100;
    @Unique private static final double SLEIGH_RIDE_REQUIREMENT = 500.0;
    @Unique private static final double POLAR_EXPRESS_DISTANCE = 500.0;
    @Unique private static final double HOUSETOP_FALL_REQUIREMENT = 5.0;
    @Unique private static final int JINGLE_BELL_PLAYER_REQUIREMENT = 5;
    @Unique private static final int ROCKIN_AROUND_TREE_PLAYER_REQUIREMENT = 3;
    @Unique private static final int CAMPFIRE_SONG_SONG_PLAYER_REQUIREMENT = 2;
    @Unique private static final int SUBSTITUTE_SANTA_PLAYER_REQUIREMENT = 10;
    @Unique private static final int HERE_COMES_SANTA_PASSENGER_REQUIREMENT = 4;

    @Unique private final ServerPlayer self = (ServerPlayer) (Object) this;
    @Unique private final Object2ObjectOpenHashMap<UUID, Vec3> nearbyPlayers = new Object2ObjectOpenHashMap<>();
    @Unique private BlockState lastBlockStateBelow = Blocks.VOID_AIR.defaultBlockState();
    @Unique private boolean hasSky = false;
    @Unique private double blueIceDistance = 0;
    @Unique private Vec3 lastBlueIcePos = null;

    @Unique private Vec3 sleighStartPos = null;
    @Unique private ResourceKey<Level> sleighStartDimension = null;
    @Unique private int coldOutsideCounter = 0;
    @Unique private int winterWonderlandCounter = 0;

    @Unique private boolean heardMobSound = false;

    @Unique private int campfireSongCounter = 0;
    @Unique private int mistletoeCounter = 0;
    @Unique private int silentNightCounter = 0;
    @Unique private Entity lastVehicle = null;
    @Unique private Vec3 minecartStartPos = null;
    @Unique private double housetopFallStartY = Double.NaN;
    @Unique private boolean wasOnStair = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        updateTargetsAndWeather();
        updateNearbyPlayers();
        updateCounters();
        updateBlockBelow();
        checkBlueChristmas();
        checkSimpleAdvancements();
        checkCampfireSong();
        checkMistletoe();
        checkSilentNight();
        checkSleighRide();
        checkPolarExpressRide();
        checkUpOnHousetop();
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void onHurt(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (source == level.damageSources().freeze() && damage > 0 && WinterGoal.LET_IT_GO.canProgress(self)) {
            WinterAttachments.TOOK_FREEZING_DAMAGE.set(self, true);
        }

        if (source.getEntity() instanceof IronGolem) WinterGoal.NAUGHTY.queueUnlock(self);
    }

    @Unique
    private void checkSimpleAdvancements() {
        if (self.isSleeping() && WinterGoal.SNOWED_IN.canProgress(self) && isSnowingOutside()) WinterGoal.SNOWED_IN.queueUnlock(self);

        if (self.tickCount % 5 == 0
                && WinterAttachments.TOOK_FREEZING_DAMAGE.get(self)
                && WinterGoal.LET_IT_GO.canProgress(self)
                && isBlockNearby(Blocks.CAMPFIRE, 5, CampfireBlock::isLitCampfire)) {
            WinterGoal.LET_IT_GO.queueUnlock(self);
        }

        if (getVehicle() instanceof Horse horse
                && horse.hasEffect(MobEffects.LEVITATION)
                && isNamed(horse, "Rudolph")
                && (getMainHandItem().is(Items.REDSTONE_TORCH) || getOffhandItem().is(Items.REDSTONE_TORCH))) {
            WinterGoal.RUDOLPH.queueUnlock(self);
        }

        if (self.tickCount % 5 == 0) {
            if (WinterGoal.TWELVE_DAYS.canProgress(self)
                    && getOffhandItem().is(Items.TURTLE_EGG) && getOffhandItem().getCount() == 2
                    && getMainHandItem().is(Items.GOLD_INGOT) && getMainHandItem().getCount() == 5) {
                List<Chicken> chickens = level().getEntitiesOfClass(Chicken.class, getBoundingBox().inflate(8.0), c -> c.distanceToSqr(self) <= 64.0);
                if (chickens.size() >= 4
                && chickens.stream().anyMatch(c -> c.onGround() && c.getBlockStateOn().is(BlockTags.LEAVES))) {
                    WinterGoal.TWELVE_DAYS.queueUnlock(self);
                }
            }

            // Here Comes Santa Claus
            if (getVehicle() instanceof HappyGhast ghast
                    && ghast.getPassengers().size() >= HERE_COMES_SANTA_PASSENGER_REQUIREMENT
                    && getY() > 150
                    && WinterGoal.HERE_COMES_SANTA.canProgress(self)
                    && hasPlayerFarBelow()) {
                WinterGoal.HERE_COMES_SANTA.queueUnlock(self);
            }
        }
    }

    @Unique
    private boolean hasPlayerFarBelow() {
        for (Vec3 pos : nearbyPlayers.values()) {
            double dx = pos.x - getX(), dz = pos.z - getZ();
            if (dx * dx + dz * dz <= 64.0 * 64.0 && pos.y <= getY() - 50.0) return true;
        }
        return false;
    }

    @Unique
    private static boolean isNamed(Entity entity, String name) {
        return entity.hasCustomName() && entity.getCustomName().getString().equals(name);
    }

    @Unique
    private void checkBlueChristmas() {
        if (!lastBlockStateBelow.is(Blocks.BLUE_ICE) || !isSprinting() || !WinterGoal.BLUE_CHRISTMAS.canProgress(self)) {
            blueIceDistance = 0;
            lastBlueIcePos = null;
            return;
        }

        Vec3 pos = position();
        if (lastBlueIcePos != null) {
            double dx = pos.x - lastBlueIcePos.x, dz = pos.z - lastBlueIcePos.z;
            double step = Math.sqrt(dx * dx + dz * dz);
            if (step < 8.0) blueIceDistance += step;
        }
        lastBlueIcePos = pos;

        if (blueIceDistance >= BLUE_CHRISTMAS_REQUIREMENT) WinterGoal.BLUE_CHRISTMAS.queueUnlock(self);
    }

    @Unique
    private void updateCounters() {
        if (hasSky || !WinterGoal.ITS_COLD_OUTSIDE.canProgress(self) || !canSnowHere()) {
            coldOutsideCounter = 0;
        } else if (coldOutsideCounter <= COLD_OUTSIDE_REQUIREMENT) {
            coldOutsideCounter++;
        }

        if (!hasSky || !WinterGoal.WINTER_WONDERLAND.canProgress(self) || !isSnowingOnPlayer()) {
            winterWonderlandCounter = 0;
        } else if (winterWonderlandCounter <= WINTER_WONDERLAND_REQUIREMENT) {
            winterWonderlandCounter++;
        }

        if (coldOutsideCounter == COLD_OUTSIDE_REQUIREMENT) WinterGoal.ITS_COLD_OUTSIDE.queueUnlock(self);
        if (winterWonderlandCounter == WINTER_WONDERLAND_REQUIREMENT) WinterGoal.WINTER_WONDERLAND.queueUnlock(self);
    }

    @Unique
    private void updateTargetsAndWeather() {
        if (self.tickCount % 5 != 0) return;
        BlockPos skyPos = BlockPos.containing(getX(), getEyeY(), getZ());
        hasSky = isSkyVisible(skyPos);
        if (!hasSky && WinterGoal.LET_IT_SNOW.canProgress(self) && canSeeSnowThroughWindow()) WinterGoal.LET_IT_SNOW.queueUnlock(self);
    }

    @Unique
    private void updateBlockBelow() {
        BlockState below = level().getBlockState(blockPosition().below());
        if (!below.is(Blocks.AIR)) lastBlockStateBelow = below;
    }

    @Unique
    private boolean isSkyVisible(BlockPos pos) {
        return level().canSeeSky(pos)
                && level().getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY();
    }

    @Unique
    private void updateNearbyPlayers() {
        nearbyPlayers.clear();
        Vec3 selfPos = position();
        for (ServerPlayer other : self.level().players()) {
            if (other == self) continue;
            Vec3 otherPos = other.position();
            double dx = otherPos.x - selfPos.x, dz = otherPos.z - selfPos.z;
            if (dx * dx + dz * dz <= NEARBY_RANGE * NEARBY_RANGE) {
                nearbyPlayers.put(other.getUUID(), otherPos);
            }
        }
    }

    @Unique
    private boolean isBlockNearby(Block block, int range, Predicate<BlockState> predicate) {
        Level level = level();
        BlockPos origin = blockPosition();
        int rangeSqr = range * range;
        return BlockPos.findClosestMatch(origin, range, range,
                pos -> level.isLoaded(pos)
                        && pos.distSqr(origin) <= rangeSqr
                        && level.getBlockState(pos).is(block)
                        && predicate.test(level.getBlockState(pos))
                ).isPresent();
    }

    @Unique
    private boolean canSeeSnowThroughWindow() {
        if (!level().isRaining()) return false;

        Vec3 eye = getEyePosition();
        Vec3 end = eye.add(getViewVector(1.0f).scale(WINDOW_RANGE));
        boolean[] sawGlass = {false};

        return BlockGetter.traverseBlocks(eye, end, level(), (lvl, pos) -> {
            if (!lvl.isLoaded(pos)) return false;

            BlockState state = lvl.getBlockState(pos);
            if (isWindow(state)) {
                sawGlass[0] = true;
                return null;
            }

            boolean open = state.getCollisionShape(lvl, pos).isEmpty() && state.getFluidState().isEmpty();
            if (!open) return false;

            if (isSkyVisible(pos) && isInSnowArea(pos, false, true)) return sawGlass[0];
            return null;
        }, ignored -> false);
    }

    @Unique
    private static boolean isWindow(BlockState state) {
        return state.is(ConventionalBlockTags.GLASS_BLOCKS) || state.is(ConventionalBlockTags.GLASS_PANES);
    }

    @Unique
    private int getNearbyPlayerCount(double maxDistance) {
        Vec3 self = position();
        double maxSqr = maxDistance * maxDistance;
        int count = 0;
        for (Vec3 pos : nearbyPlayers.values()) {
            if (pos.distanceToSqr(self) <= maxSqr) count++;
        }
        return count;
    }

    @Unique private boolean canSnowHere() { return isInSnowArea(blockPosition(), false, false); }
    @Unique private boolean isSnowingOutside() { return isInSnowArea(blockPosition(), false, true); }
    @Unique private boolean isSnowingOnPlayer() { return isInSnowArea(blockPosition(), true, true); }

    @Unique private boolean isInSnowArea(BlockPos pos, boolean needsSky, boolean needsActive) {
        if (needsActive && !level().isRaining()) return false;
        if (needsSky && !hasSky) return false;
        return level().getBiome(pos).value().getPrecipitationAt(pos, level().getSeaLevel()) == Biome.Precipitation.SNOW;
    }

    @Override
    public void clover$onBellRung() {
        countJingleBell();
        if (WinterAttachments.POLAR_EXPRESS_ARRIVED.get(self))
            WinterGoal.POLAR_EXPRESS.queueUnlock(self);
    }

    @Unique
    private void countJingleBell() {
        if (!WinterGoal.JINGLE_BELLS.canProgress(self)) return;

        int currentCount = WinterAttachments.JINGLE_BELL_COUNTER.get(self);
        if (currentCount > 100 || getNearbyPlayerCount(32.0f) < JINGLE_BELL_PLAYER_REQUIREMENT) return;
        if (WinterAttachments.JINGLE_BELL_COUNTER.update(self, old -> old + 1) == 100)
            WinterGoal.JINGLE_BELLS.queueUnlock(self);
    }

    @Override
    public void clover$onBonemealUsed(BlockPos pos, BlockState before, BlockState after) {
        if (before.is(Blocks.SPRUCE_SAPLING)
                && after.is(Blocks.SPRUCE_LOG)
                && WinterGoal.CHRISTMAS_TREE.canProgress(self)) {
            WinterAttachments.CHRISTMAS_TREE.set(self, ChristmasTreeProgress.at(pos));
        }
    }

    @Override
    public void clover$onBlockPlaced(BlockPos pos, BlockState state) {
        if (WinterGoal.CHRISTMAS_TREE.canProgress(self)) {
            ChristmasTreeProgress tree = WinterAttachments.CHRISTMAS_TREE.get(self);
            BlockPos base = tree.base().orElse(null);

            if (base != null
                    && !tree.placedStar()
                    && state.is(Blocks.GLOWSTONE)
                    && pos.getX() == base.getX()
                    && pos.getZ() == base.getZ()
                    && pos.getY() > base.getY()
                    && level().getBlockState(pos.below()).is(Blocks.SPRUCE_LEAVES)
            ) {
                WinterAttachments.CHRISTMAS_TREE.set(self, tree.withStar());
            }

            int range = MAX_CHRISTMAS_TREE_DECORATION_DISTANCE * MAX_CHRISTMAS_TREE_DECORATION_DISTANCE;

            if (base != null
                    && tree.placedStar()
                    && pos.distSqr(base) <= range
                    && state.getBlock() instanceof LanternBlock
                    && tree.lanternsPlaced() <= 10
            ) {
                int lanterns = WinterAttachments.CHRISTMAS_TREE.update(self, ChristmasTreeProgress::withLantern).lanternsPlaced();
                if (lanterns == 10) WinterGoal.CHRISTMAS_TREE.queueUnlock(self);
            }
        }

        DeckHallsProgress progress = WinterAttachments.DECK_HALLS.get(self);

        if (WinterGoal.DECK_HALLS.canProgress(self)) {
            if (state.is(Blocks.RED_CANDLE) && progress.redCandlesPlaced() < RED_CANDLES_NEEDED)
                WinterAttachments.DECK_HALLS.update(self, DeckHallsProgress::withRedPlaced);

            if (state.is(Blocks.GREEN_CANDLE) && progress.greenCandlesPlaced() < GREEN_CANDLES_NEEDED)
                WinterAttachments.DECK_HALLS.update(self, DeckHallsProgress::withGreenPlaced);

            if (state.is(Blocks.SWEET_BERRY_BUSH) && progress.sweetBerryBushesPlaced() < SWEET_BERRY_BUSHES_NEEDED)
                WinterAttachments.DECK_HALLS.update(self, DeckHallsProgress::withBushPlaced);

            checkDeckHalls();
        }

        if (isOxidizedStatue(state)
                && level().getBlockState(pos.below()).getBlock() instanceof ShelfBlock
                && WinterGoal.ELF_ON_THE_SHELF.canProgress(self)) {
            WinterAttachments.ELF_SHELF_POS.set(self, Optional.of(pos.below()));
        }
    }

    @Unique
    private void checkDeckHalls() {
        DeckHallsProgress progress = WinterAttachments.DECK_HALLS.get(self);

        if (progress.redCandlesPlaced() >= RED_CANDLES_NEEDED && progress.redCandlesLit() >= RED_CANDLES_NEEDED
                && progress.greenCandlesPlaced() >= GREEN_CANDLES_NEEDED && progress.greenCandlesLit() >= GREEN_CANDLES_NEEDED
                && progress.sweetBerryBushesPlaced() >= SWEET_BERRY_BUSHES_NEEDED)
            WinterGoal.DECK_HALLS.queueUnlock(self);
    }

    @Unique
    private void checkCampfireSong() {
        if (self.tickCount % 5 != 0) return;
        if (!WinterGoal.CAMPFIRE_SONG_SONG.canProgress(self)
                || getNearbyPlayerCount(16.0) < CAMPFIRE_SONG_SONG_PLAYER_REQUIREMENT
                || !isBlockNearby(Blocks.CAMPFIRE, 5, CampfireBlock::isLitCampfire)) {
            campfireSongCounter = 0;
        } else if (campfireSongCounter <= CAMPFIRE_SONG_REQUIREMENT) {
            campfireSongCounter += 5;
        }
        if (campfireSongCounter == CAMPFIRE_SONG_REQUIREMENT) WinterGoal.CAMPFIRE_SONG_SONG.queueUnlock(self);
    }

    @Unique
    private void checkMistletoe() {
        boolean gazing = false;
        if (WinterGoal.UNDER_MISTLETOE.canProgress(self) && isUnderMistletoe(self)) {
            for (ServerPlayer other : self.level().players()) {
                if (other != self
                        && distanceToSqr(other) <= 4.0
                        && isUnderMistletoe(other)
                        && isLookingAt(self, other)
                        && isLookingAt(other, self)) {
                    gazing = true;
                    break;
                }
            }
        }

        if (!gazing) mistletoeCounter = 0;
        else if (mistletoeCounter <= MISTLETOE_REQUIREMENT) mistletoeCounter++;
        if (mistletoeCounter == MISTLETOE_REQUIREMENT) WinterGoal.UNDER_MISTLETOE.queueUnlock(self);
    }

    @Unique
    private boolean isUnderMistletoe(Player player) {
        BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        return CaveVines.hasGlowBerries(level().getBlockState(head))
                || CaveVines.hasGlowBerries(level().getBlockState(head.above()));
    }

    @Unique
    private static boolean isLookingAt(Player from, Player to) {
        Vec3 toTarget = to.getEyePosition().subtract(from.getEyePosition()).normalize();
        return from.getViewVector(1.0f).dot(toTarget) > 0.95;
    }

    @Unique
    private void checkSilentNight() {
        boolean heard = heardMobSound;
        heardMobSound = false;

        long time = level().getOverworldClockTime() % 24000;
        boolean night = time >= 13000 && time < 23000;

        if (!night || heard || self.isSleeping()
                || level().dimension() != Level.OVERWORLD
                || !WinterGoal.SILENT_NIGHT.canProgress(self)) {
            silentNightCounter = 0;
        } else if (silentNightCounter <= SILENT_NIGHT_REQUIREMENT) {
            silentNightCounter++;
        }
        if (silentNightCounter == SILENT_NIGHT_REQUIREMENT) WinterGoal.SILENT_NIGHT.queueUnlock(self);
    }

    @Unique
    private void checkSleighRide() {
        if (!(getVehicle() instanceof AbstractBoat boat)
                || !WinterGoal.SLEIGH_RIDE.canProgress(self)
                || boat.getPassengers().stream().noneMatch(p -> p != self && p instanceof Player)
                || !isOnIce(boat)
                || (sleighStartPos != null && level().dimension() != sleighStartDimension)) {
            sleighStartPos = null;
            return;
        }

        Vec3 pos = boat.position();
        if (sleighStartPos == null) {
            sleighStartPos = pos;
            sleighStartDimension = level().dimension();
            return;
        }

        double dx = pos.x - sleighStartPos.x, dz = pos.z - sleighStartPos.z;

        if (dx * dx + dz * dz >= SLEIGH_RIDE_REQUIREMENT * SLEIGH_RIDE_REQUIREMENT)
            WinterGoal.SLEIGH_RIDE.queueUnlock(self);
    }

    @Unique
    private static boolean isOnIce(Entity entity) {
        return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.ICE);
    }

    @Unique
    private void checkPolarExpressRide() {
        Entity vehicle = getVehicle();
        if (vehicle == lastVehicle) return;

        if (lastVehicle instanceof AbstractMinecart && minecartStartPos != null) {
            double dx = getX() - minecartStartPos.x, dz = getZ() - minecartStartPos.z;
            if (dx * dx + dz * dz >= POLAR_EXPRESS_DISTANCE * POLAR_EXPRESS_DISTANCE && canSnowHere()) {
                WinterAttachments.POLAR_EXPRESS_ARRIVED.set(self, true);
            }
            minecartStartPos = null;
        }

        if (vehicle instanceof AbstractMinecart
                && WinterGoal.POLAR_EXPRESS.canProgress(self)
                && !canSnowHere()) {
            minecartStartPos = position();
        }

        lastVehicle = vehicle;
    }

    @Unique
    private void checkUpOnHousetop() {
        if (!WinterGoal.UP_ON_HOUSETOP.canProgress(self)
                || isPassenger() || isFallFlying() || isInWater() || getAbilities().flying) {
            housetopFallStartY = Double.NaN;
            wasOnStair = false;
            return;
        }

        if (onGround()) {
            if (!Double.isNaN(housetopFallStartY)
                    && housetopFallStartY - getY() >= HOUSETOP_FALL_REQUIREMENT
                    && isBlockNearby(Blocks.CAMPFIRE, 3, state -> true)) {
                WinterGoal.UP_ON_HOUSETOP.queueUnlock(self);
            }
            housetopFallStartY = Double.NaN;
            wasOnStair = getBlockStateOn().getBlock() instanceof StairBlock;
        } else if (wasOnStair) {
            housetopFallStartY = getY();
            wasOnStair = false;
        }
    }

    @Override
    public void clover$onBlockLit(BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof CandleBlock)) return;
        if (!WinterGoal.DECK_HALLS.canProgress(self)) return;
        int candles = state.getValue(CandleBlock.CANDLES);
        DeckHallsProgress progress = WinterAttachments.DECK_HALLS.get(self);
        if (state.is(Blocks.RED_CANDLE) && progress.redCandlesLit() < RED_CANDLES_NEEDED) {
            WinterAttachments.DECK_HALLS.update(self, old -> old.withRedLit(candles));
        } else if (state.is(Blocks.GREEN_CANDLE) && progress.greenCandlesLit() < GREEN_CANDLES_NEEDED) {
            WinterAttachments.DECK_HALLS.update(self, old -> old.withGreenLit(candles));
        }
        checkDeckHalls();
    }

    @Override
    public void clover$onItemGiven(ServerPlayer receiver, Item item, int count) {
        if (item == Items.NETHERITE_INGOT) WinterGoal.MERRY_CHRISTMAS.queueUnlock(self);
        if (item == Items.DIAMOND
                && WinterGoal.SUBSTITUTE_SANTA.canProgress(self)
                && !WinterAttachments.SUBSTITUTE_SANTA.get(self).diamondRecipients().contains(receiver.getUUID())
        ) {
            WinterAttachments.SUBSTITUTE_SANTA.update(self, old -> old.withPlayer(receiver.getUUID()));
        }
    }

    @Override
    public void clover$onItemConsumed(ItemStack stack) {
        SubstituteSantaProgress progress = WinterAttachments.SUBSTITUTE_SANTA.get(self);
        if (!WinterGoal.SUBSTITUTE_SANTA.canProgress(self)
                || progress.diamondRecipients().size() < SUBSTITUTE_SANTA_PLAYER_REQUIREMENT) return;

        if (progress.cookiesEaten() < 16) {
            if (stack.is(Items.COOKIE)) WinterAttachments.SUBSTITUTE_SANTA.update(self, SubstituteSantaProgress::withCookieEaten);
        } else if (stack.is(Items.MILK_BUCKET)
                && progress.milkDrunk() < 3
                && WinterAttachments.SUBSTITUTE_SANTA.update(self, SubstituteSantaProgress::withMilkDrunk).milkDrunk() == 3) {
            WinterGoal.SUBSTITUTE_SANTA.queueUnlock(self);
        }
    }

    @Override
    public void clover$onEntityInteract(Entity target, ItemStack stack) {
        if (!stack.is(Items.GOLDEN_DANDELION)) return;
        if (target instanceof Wolf wolf && wolf.isBaby() && wolf.hasCustomName() && wolf.isOwnedBy(self)) {
            WinterGoal.PUPPY.queueUnlock(self);
        } else if (target instanceof Fox fox && fox.getVariant() == Fox.Variant.SNOW && fox.isBaby() && fox.hasCustomName() && isNamed(fox, "Santa")) {
            WinterGoal.SANTA_BABY.queueUnlock(self);
        } else if (target instanceof Sniffer sniffer && sniffer.isBaby()) {
            WinterGoal.HIPPOPOTAMUS.queueUnlock(self);
        }
    }

    @Override
    public void clover$onZombieVillagerCured() {
        WinterGoal.OR_NICE.queueUnlock(self);
    }

    @Override
    public void clover$onNoteBlockPunched(BlockState state) {
        if (state.getValue(NoteBlock.INSTRUMENT) != NoteBlockInstrument.BELL || !WinterGoal.JINGLE_BELL_ROCK.canProgress(self)) return;
        if (WinterAttachments.NOTE_BLOCK_PUNCH_COUNTER.get(self) < 25
                && WinterAttachments.NOTE_BLOCK_PUNCH_COUNTER.update(self, old -> old + 1) == 25)
            WinterGoal.JINGLE_BELL_ROCK.queueUnlock(self);
    }

    @Override
    public void clover$onDiscInserted(BlockPos jukeboxPos) {
        if (!WinterGoal.ROCKING_AROUND_TREE.canProgress(self) || getNearbyPlayerCount(16.0) < ROCKIN_AROUND_TREE_PLAYER_REQUIREMENT) return;
        Level level = level();
        boolean nearSpruce = BlockPos.findClosestMatch(jukeboxPos, 10, 10,
                p -> p.distSqr(jukeboxPos) <= 100 && level.isLoaded(p) && level.getBlockState(p).is(Blocks.SPRUCE_LOG)).isPresent();
        if (nearSpruce) WinterGoal.ROCKING_AROUND_TREE.queueUnlock(self);
    }

    @Override
    public void clover$onShelfUsed(BlockPos shelfPos) {
        Optional<BlockPos> elfShelfPos = WinterAttachments.ELF_SHELF_POS.get(self);
        if (elfShelfPos.isEmpty() || !shelfPos.equals(elfShelfPos.get())) return;
        if (!isOxidizedStatue(level().getBlockState(shelfPos.above()))) return;
        if (level().getBlockEntity(shelfPos) instanceof ShelfBlockEntity shelf
                && shelf.getItems().stream().noneMatch(ItemStack::isEmpty)) {
            WinterGoal.ELF_ON_THE_SHELF.queueUnlock(self);
        }
    }

    @Unique
    private static boolean isOxidizedStatue(BlockState state) {
        return state.is(Blocks.OXIDIZED_COPPER_GOLEM_STATUE) || state.is(Blocks.WAXED_OXIDIZED_COPPER_GOLEM_STATUE);
    }

    @Override
    public void clover$onHeardMobSound() {
        heardMobSound = true;
    }

    @Override
    public void clover$onFireworkLaunched(ItemStack rocket) {
        if (level().dimension() != Level.OVERWORLD) return;
        Fireworks fireworks = rocket.get(DataComponents.FIREWORKS);
        if (fireworks == null || fireworks.explosions().stream().noneMatch(e -> e.shape() == FireworkExplosion.Shape.CREEPER)) return;
        long time = level().getOverworldClockTime() % 24000;
        if (Math.abs(time - 18000) <= 1200) WinterGoal.HAPPY_NEW_YEAR.queueUnlock(self);
    }
}

//? }