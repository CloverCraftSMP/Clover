package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import net.minecraft.advancements.criterion.PlayerInteractTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInteractTrigger.class)
public class PlayerInteractTriggerMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void onInteract(ServerPlayer player, ItemStack stack, Entity target, CallbackInfo ci) {
        if (player instanceof AdvancementDuck duck) duck.clover$onEntityInteract(target, stack);
    }
}

//? }