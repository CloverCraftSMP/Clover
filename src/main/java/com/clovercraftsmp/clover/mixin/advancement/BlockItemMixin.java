package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.duck.AdvancementDuck;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/criterion/ItemUsedOnLocationTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemInstance;)V"))
    private void onPlaceBlock(ItemUsedOnLocationTrigger instance, ServerPlayer player, BlockPos pos, ItemInstance tool, Operation<Void> original) {
        original.call(instance, player, pos, tool);
        if (player instanceof AdvancementDuck duck) duck.clover$onBlockPlaced(pos, player.level().getBlockState(pos));
    }
}

//? }