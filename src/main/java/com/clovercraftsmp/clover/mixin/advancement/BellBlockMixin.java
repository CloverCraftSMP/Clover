package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("resource")
@Mixin(BellBlock.class)
public class BellBlockMixin {
    @Inject(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/resources/Identifier;)V"))
    private void onPlayerHitBell(Level level, BlockState state, BlockHitResult hitResult, Player player, boolean requireHitFromCorrectSide, CallbackInfoReturnable<Boolean> cir) {
        if (!(player.level() instanceof ServerLevel)) return;
        if (player instanceof AdvancementDuck duck) duck.clover$onBellRung();
    }
}

//? }