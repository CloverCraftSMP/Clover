package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import net.minecraft.advancements.criterion.CuredZombieVillagerTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CuredZombieVillagerTrigger.class)
public class CuredZombieVillagerTriggerMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void onCured(ServerPlayer player, Zombie zombie, Villager villager, CallbackInfo ci) {
        if (player instanceof AdvancementDuck duck) duck.clover$onZombieVillagerCured();
    }
}

//? }