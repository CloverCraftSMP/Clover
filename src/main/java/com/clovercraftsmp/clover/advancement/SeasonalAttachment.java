package com.clovercraftsmp.clover.advancement;

import com.clovercraftsmp.clover.Clover;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.UnaryOperator;

public final class SeasonalAttachment<T> {
    private final Season season;
    private final AttachmentType<SeasonalValue<T>> type;
    private final T defaultValue;

    public SeasonalAttachment(Season season, String name, Codec<T> codec, T defaultValue) {
        this.season = season;
        this.defaultValue = defaultValue;
        this.type = AttachmentRegistry.create(
                Clover.id("seasonal/" + season.key() + "/" + name),
                b -> b.persistent(SeasonalValue.codec(codec)).copyOnDeath());
    }

    private int currentYear() {
        return season.seasonYear(Season.today());
    }

    public T get(ServerPlayer player) {
        SeasonalValue<T> stored = player.getAttached(type);
        return stored != null && stored.year() == currentYear() ? stored.value() : defaultValue;
    }

    public void set(ServerPlayer player, T value) {
        player.setAttached(type, new SeasonalValue<>(currentYear(), value));
    }

    public T update(ServerPlayer player, UnaryOperator<T> op) {
        T next = op.apply(get(player));
        set(player, next);
        return next;
    }
}
