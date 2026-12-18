package com.clovercraftsmp.clover.mixin.feature.strawbed;

//? if >= 26.1 {

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@IfModLoaded("drops_backport")
@Mixin(RecipeManager.class)
public class StrawBedRecipeMixin {
    @Unique private static final Identifier DROPS_STRAW_BED = Identifier.withDefaultNamespace("straw_bed");

    @WrapOperation(
            method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/SimpleJsonResourceReloadListener;scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V")
    )
    private <T> void clover$removeStrawBedRecipe(ResourceManager manager, FileToIdConverter lister, DynamicOps<JsonElement> ops,
                                                 Codec<T> codec, Map<Identifier, T> output, Operation<Void> original) {
        original.call(manager, lister, ops, codec, output);
        output.remove(DROPS_STRAW_BED);
    }
}

//? }