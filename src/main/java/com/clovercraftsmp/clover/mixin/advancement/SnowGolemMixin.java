package com.clovercraftsmp.clover.mixin.advancement;

//? if >= 26.1 {

import com.clovercraftsmp.clover.advancement.WinterGoal;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SnowGolem.class)
public abstract class SnowGolemMixin extends AbstractGolem implements RangedAttackMob, Shearable {
    protected SnowGolemMixin(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    @SuppressWarnings("resource")
    @Inject(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/golem/SnowGolem;shear(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/sounds/SoundSource;Lnet/minecraft/world/item/ItemStack;)V"))
    private void onShear(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        SnowGolem self = (SnowGolem) (Object) this;
        if (!(self.level() instanceof ServerLevel)) return;

        Component customName = this.getCustomName();
        if (customName != null && customName.getString().equals("Frosty")) {
            WinterGoal.FROSTY_THE_SNOWMAN.queueUnlock((ServerPlayer) player);
        }
    }
}

//? }