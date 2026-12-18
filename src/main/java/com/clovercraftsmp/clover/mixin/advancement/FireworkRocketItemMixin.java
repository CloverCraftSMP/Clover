package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketItem.class)
public class FireworkRocketItemMixin {
    @WrapOperation(method = {"useOn", "use"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectile(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/projectile/Projectile;"))
    private Projectile onLaunch(Projectile projectile, ServerLevel level, ItemStack stack, Operation<Projectile> original) {
        Projectile result = original.call(projectile, level, stack);
        if (projectile instanceof FireworkRocketEntity rocket && rocket.getOwner() instanceof AdvancementDuck duck) {
            duck.clover$onFireworkLaunched(rocket.getItem());
        }
        return result;
    }
}

//? }