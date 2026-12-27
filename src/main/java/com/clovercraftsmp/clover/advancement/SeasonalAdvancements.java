package com.clovercraftsmp.clover.advancement;

import com.clovercraftsmp.clover.util.AdvancementUtil;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;

import java.time.LocalDate;

public final class SeasonalAdvancements {
    private static final int CHECK_INTERFAL_TICKS = 20 * 60;

    private SeasonalAdvancements() {}

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            TickTask task = new TickTask(server.getTickCount(), () -> unlockActiveSeasons(server, player));
            //? if >= 26.1
            server.schedule(task);
            //? if <= 1.21.1
            //server.tell(task);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CHECK_INTERFAL_TICKS != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                unlockActiveSeasons(server, player);
                //? if >= 26.1
                WinterGoal.checkAllComplete(player);
            }
        });
    }

    private static void unlockActiveSeasons(MinecraftServer server, ServerPlayer player) {
        LocalDate today = LocalDate.now(Season.ZONE);
        for (Season season : Season.values()) {
            if (!season.isActive(today)) continue;
            Identifier root = season.root(season.seasonYear(today));
            if (server.getAdvancements().get(root) == null) continue;
            AdvancementUtil.grant(player, root);
        }
    }
}
