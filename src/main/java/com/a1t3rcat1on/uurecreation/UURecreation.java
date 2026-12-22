package com.a1t3rcat1on.uurecreation;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class UURecreation implements ModInitializer {
    private static final String MOD_ID = "uurecreation";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("unstable")
                .then(Commands.literal("version")
                    .executes(ctx -> {
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("Unstable Universe Recreation 0.1.0-alpha (Minecraft 1.21.11)"),
                            false
                        );
                        return 1;
                    }))
                .then(Commands.literal("load")
                    .then(Commands.argument("build", StringArgumentType.word())
                        .executes(ctx -> stageBuild(
                            ctx.getSource(),
                            StringArgumentType.getString(ctx, "build")
                        ))))
                .then(Commands.literal("tp")
                    .then(Commands.argument("build", StringArgumentType.word())
                        .executes(ctx -> {
                            ctx.getSource().sendFailure(Component.literal(
                                "Teleport destinations are not implemented in this alpha. Add spawn metadata support in a later build."
                            ));
                            return 0;
                        }))
                )
            )
        );
    }

    private static int stageBuild(net.minecraft.commands.CommandSourceStack source, String buildName) {
        if (!buildName.matches("[A-Za-z0-9_-]{1,48}")) {
            source.sendFailure(Component.literal("Invalid build name. Use letters, numbers, _ or - (max 48 characters)."));
            return 0;
        }

        Path worldRoot = source.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        Path packs = worldRoot.resolve("unstable-builds").normalize();
        Path archive = packs.resolve(buildName + ".zip").normalize();
        Path stagedRoot = worldRoot.resolve("unstable-staged").resolve(buildName).normalize();

        if (!archive.startsWith(packs) || !Files.isRegularFile(archive)) {
            source.sendFailure(Component.literal("Build pack not found: " + archive));
            return 0;
        }

        try {
            if (Files.exists(stagedRoot)) {
                deleteTree(stagedRoot);
            }
            Files.createDirectories(stagedRoot);

            int extracted = 0;
            try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    Path target = stagedRoot.resolve(entry.getName()).normalize();
                    if (!target.startsWith(stagedRoot)) {
                        throw new IOException("Unsafe ZIP entry path: " + entry.getName());
                    }
                    if (entry.isDirectory()) {
                        Files.createDirectories(target);
                    } else {
                        if (target.getParent() != null) Files.createDirectories(target.getParent());
                        Files.copy(zip, target);
                        extracted++;
                    }
                    zip.closeEntry();
                }
            }

            final int count = extracted;
            source.sendSuccess(() -> Component.literal(
                "Staged build '" + buildName + "' (" + count + " files) in world/unstable-staged/" +
                buildName + ". This alpha does NOT apply the build to loaded chunks yet."
            ), false);
            return 1;
        } catch (Exception exception) {
            source.sendFailure(Component.literal("Could not stage build: " + exception.getMessage()));
            return 0;
        }
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (var paths = Files.walk(root)) {
            for (Path path : paths.sorted((a, b) -> b.compareTo(a)).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}
