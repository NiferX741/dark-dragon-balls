package com.darkdragonballs;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * DragonMineZ only registers ball items from the game directory's dragonballs folder,
 * and it reads that folder while it is starting. A dedicated server does not have the
 * CurseForge instance folder, so the pack has to be written out before that read.
 */
public final class DarkDragonPackInstaller {
    private static final String[] FILES = {
        "definitions/ballset.json",
        "definitions/dragon.json",
        "definitions/wishes.json",
        "assets/ballset.json",
        "assets/dragon.json"
    };

    private DarkDragonPackInstaller() {
    }

    public static void install() {
        Path root = FMLPaths.GAMEDIR.get().resolve("dragonballs").resolve("dark_dragon_balls");
        try {
            Files.createDirectories(root.resolve("definitions"));
            Files.createDirectories(root.resolve("assets"));
            ClassLoader loader = DarkDragonPackInstaller.class.getClassLoader();
            for (String file : FILES) {
                try (InputStream in = loader.getResourceAsStream("darkdragonballs/pack/" + file)) {
                    if (in == null) {
                        System.err.println("[darkdragonballs] Missing bundled pack file " + file);
                        continue;
                    }
                    Files.copy(in, root.resolve(file), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            System.out.println("[darkdragonballs] Dark dragon ball pack ready at " + root.toAbsolutePath());
        } catch (IOException exception) {
            System.err.println("[darkdragonballs] Failed to install the dark dragon ball pack: " + exception.getMessage());
        }
    }
}
