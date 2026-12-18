package com.clovercraftsmp.clover.duck;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public interface AdvancementDuck {
    void clover$onBellRung();
    void clover$onBonemealUsed(BlockPos pos, BlockState before, BlockState after);
    void clover$onBlockPlaced(BlockPos pos, BlockState state);
    void clover$onBlockLit(BlockPos pos, BlockState state);
    void clover$onItemGiven(ServerPlayer receiver, Item item, int count);
    void clover$onItemConsumed(ItemStack stack);
    void clover$onEntityInteract(Entity target, ItemStack stack);
    void clover$onZombieVillagerCured();
    void clover$onNoteBlockPunched(BlockState state);
    void clover$onDiscInserted(BlockPos jukeboxPos);
    void clover$onShelfUsed(BlockPos shelfPos);
    void clover$onHeardMobSound();
    void clover$onFireworkLaunched(ItemStack rocket);
}
