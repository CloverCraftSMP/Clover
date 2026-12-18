package com.clovercraftsmp.clover.util;

import com.clovercraftsmp.clover.Clover;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;

@SuppressWarnings("resource")
public final class AdvancementUtil {
    private AdvancementUtil() {}

    public static final String GRANTED = "granted";

    public static boolean canProgress(ServerPlayer player, Identifier id) {
        ServerAdvancementManager manager = player.level().getServer().getAdvancements();
        AdvancementHolder advancement = manager.get(id);
        if (advancement == null) return false;
        PlayerAdvancements advancements = player.getAdvancements();
        AdvancementHolder parent = advancement.value().parent().map(manager::get).orElse(null);
        return (parent == null || advancements.getOrStartProgress(parent).isDone())
                && (!advancements.getOrStartProgress(advancement).isDone());
    }

    public static boolean isUnlocked(ServerPlayer player, Identifier id) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(id);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static void grant(ServerPlayer player, Identifier id) {
        MinecraftServer server = player.level().getServer();
        if (!server.isSameThread()) {
            UUID uuid = player.getUUID();
            server.execute(() -> {
                ServerPlayer online = server.getPlayerList().getPlayer(uuid);
                if (online != null) grant(online, id);
            });
            return;
        }

        if (server.getPlayerList().getPlayer(player.getUUID()) != player) return;

        AdvancementHolder holder = server.getAdvancements().get(id);
        if (holder == null) {
            Clover.LOGGER.warn("Tried to grant unknown advancement: {}", id);
            return;
        }

        PlayerAdvancements advancements = player.getAdvancements();
        AdvancementProgress progress = advancements.getOrStartProgress(holder);
        if (progress.isDone()) return;

        Optional<Identifier> parent = holder.value().parent();
        if (parent.isPresent() && !isUnlocked(player, parent.get())) return;

        for (String criterion : progress.getRemainingCriteria()) {
            advancements.award(holder, criterion);
        }
    }
}
