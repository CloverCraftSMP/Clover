package com.clovercraftsmp.clover.mixin.feature.strawbed;

//? if >= 26.1 {

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.rebel459.drops_backport.block.bed.StrawBedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("drops_backport")
@Mixin(StrawBedBlock.class)
public class StrawBedMixin {
    @Inject(method = "destroyBed", at = @At(ordinal = 0, value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private void clover$dropStrawBed(Level level, BlockPos pos, CallbackInfo ci) {
        Block.popResource(level, pos, new ItemStack((Block) (Object) this));
    }
}

//? }