package com.clovercraftsmp.clover.mixin.fix.luckperms;

//? if >= 26.1 {

import com.clovercraftsmp.clover.Clover;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.stream.Stream;

@IfModLoaded("luckperms")
@Mixin(me.lucko.luckperms.fabric.LPFabricBootstrap.class)
public class LPFabricBootstrapMixin {
    @Inject(method = "getDataDirectory", at = @At("HEAD"), cancellable = true)
    private void redirectDataDirectory(CallbackInfoReturnable<Path> cir) {
        cir.setReturnValue(FabricLoader.getInstance().getConfigDir().resolve("luckperms"));
    }

    @Inject(method = "onInitializeServer", at = @At("HEAD"))
    private void migrateLegacyDataDirectory(CallbackInfo ci) {
        Path legacy = FabricLoader.getInstance().getGameDir().resolve("mods").resolve("luckperms");
        Path target = FabricLoader.getInstance().getConfigDir().resolve("luckperms");
        if (!Files.isDirectory(legacy)) return;

        if (Files.exists(target) && !Files.isDirectory(target)) {
            Clover.LOGGER.error("Failed to migrate LuckPerms data directory; target exists and is not a directory");
            return;
        }

        try {
            Files.createDirectories(target);
            clover$mergeInto(legacy, target);
            try (Stream<Path> s = Files.list(legacy)) {
                if (s.findAny().isEmpty()) Files.delete(legacy);
                else Clover.LOGGER.warn("Some LuckPerms files could not be migrated; left in {}", legacy);
            }
        } catch (IOException e) {
            Clover.LOGGER.error("Failed to migrate LuckPerms data directory", e);
        }
    }

    @Unique
    private static void clover$mergeInto(Path from, Path to) throws IOException {
        Files.walkFileTree(from, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Files.createDirectories(to.resolve(from.relativize(dir).toString()));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attr) throws IOException {
                Path dest = to.resolve(from.relativize(file).toString());
                if (Files.exists(dest)) {
                    Clover.LOGGER.warn("LuckPerms migration: {} already exists, leaving {} in place", dest, file);
                } else {
                    Files.move(file, dest);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (exc != null) throw exc;
                if (!dir.equals(from)) {
                    try (Stream<Path> s = Files.list(dir)) {
                        if (s.findAny().isEmpty()) Files.delete(dir);
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }
}

//? }