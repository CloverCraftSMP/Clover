package com.clovercraftsmp.clover.advancement;

import com.clovercraftsmp.clover.Clover;
import net.minecraft.resources.Identifier;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.util.Optional;

public enum Season {
    WINTER("winter", MonthDay.of(12, 1), MonthDay.of(2, 1));

    // TODO: Move this to config
    public static final ZoneId ZONE = ZoneId.of("America/New_York");

    private final String key;
    private final MonthDay start; // inclusive
    private final MonthDay end;   // exclusive

    Season(String key, MonthDay start, MonthDay end) {
        this.key = key;
        this.start = start;
        this.end = end;
    }

    public String key() { return key; }

    private boolean wrapsYear() {
        return end.isBefore(start);
    }

    public boolean isActive(LocalDate date) {
        MonthDay day = MonthDay.from(date);
        return wrapsYear()
                ? !day.isBefore(start) || day.isBefore(end)
                : !day.isBefore(start) && day.isBefore(end);
    }

    public int seasonYear(LocalDate date) {
        return wrapsYear() && MonthDay.from(date).isBefore(start) ? date.getYear() - 1 : date.getYear();
    }

    public Identifier root(int year) {
        return Clover.id("seasonal/" + key + "_" + year + "/root");
    }

    public Identifier advancement(int year, String name) {
        return Clover.id("seasonal/" + key + "_" + year + "/" + name);
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public Optional<Identifier> currentAdvancement(String name) {
        LocalDate today = today();
        return isActive(today) ? Optional.of(advancement(seasonYear(today), name)) : Optional.empty();
    }
}