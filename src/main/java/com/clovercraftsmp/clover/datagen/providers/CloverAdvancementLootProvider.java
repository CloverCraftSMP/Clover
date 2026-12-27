package com.clovercraftsmp.clover.datagen.providers;

//? if >= 26.1 {

import com.clovercraftsmp.clover.advancement.Season;
import com.clovercraftsmp.clover.advancement.WinterGoal;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class CloverAdvancementLootProvider extends SimpleFabricLootTableSubProvider {
    public static ResourceKey<LootTable> iouKey(Identifier advancement) {
        return ResourceKey.create(Registries.LOOT_TABLE, advancement.withPrefix("advancement_reward/"));
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        for (WinterGoal goal : WinterGoal.values()) if (goal.isChallenge) iou(output, goal);
    }

    public CloverAdvancementLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture, LootContextParamSets.ADVANCEMENT_REWARD);
    }

    private static void iou(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output, WinterGoal goal) {
        int year = 2026;

        Component page = Component.literal(String.format("""
                You are hereby granted 1 (one) item reward for completing:
                
                %s (%d).
                
                Please do not lose this book. You may redeem your reward by giving this book to any member of staff.""", goal.title, year));

        output.accept(iouKey(Season.WINTER.advancement(year, goal.id)), LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(Items.WRITTEN_BOOK)
                        .apply(SetComponentsFunction.setComponent(
                                DataComponents.WRITTEN_BOOK_CONTENT,
                                new WrittenBookContent(
                                        Filterable.passThrough("I.O.U."),
                                        "CloverCraft Mod Team",
                                        3,
                                        List.of(Filterable.passThrough(page)),
                                        true
                                )
                        ))
                )
        ));
    }
}

//? }