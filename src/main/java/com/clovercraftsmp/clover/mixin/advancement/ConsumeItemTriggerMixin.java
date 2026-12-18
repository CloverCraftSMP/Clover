package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import net.minecraft.advancements.criterion.ConsumeItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConsumeItemTrigger.class)
public class ConsumeItemTriggerMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void onConsume(ServerPlayer player, ItemStack stack, CallbackInfo ci) {
        if (player instanceof AdvancementDuck duck) duck.clover$onItemConsumed(stack);
    }
}

//? }