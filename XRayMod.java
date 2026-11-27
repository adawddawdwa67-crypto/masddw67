package com.xraymod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class XRayMod implements ClientModInitializer {

    public static final String MOD_ID = "xray_ultimate";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final String PACK_FILENAME = "XRay_Ultimate_v5.4.0.zip";
    private boolean done = false;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[X-Ray Ultimate] Initializing...");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!done) {
                done = true;
                installPack(client);
            }
        });
    }

    private void installPack(MinecraftClient client) {
        Path packDir = client.getResourcePackDir();

        try {
            Files.createDirectories(packDir);
        } catch (IOException e) {
            LOGGER.error("[X-Ray Ultimate] Cannot create resourcepacks dir", e);
            return;
        }

        Path target = packDir.resolve(PACK_FILENAME);

        try (InputStream in = XRayMod.class.getResourceAsStream("/resourcepacks/" + PACK_FILENAME)) {
            if (in == null) {
                LOGGER.error("[X-Ray Ultimate] Pack not found in jar!");
                return;
            }
            if (!Files.exists(target)) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                LOGGER.info("[X-Ray Ultimate] Installed: {}", target);
            } else {
                LOGGER.info("[X-Ray Ultimate] Already installed, skipping.");
            }
        } catch (IOException e) {
            LOGGER.error("[X-Ray Ultimate] Failed to extract pack", e);
            return;
        }

        enableInOptions(client, PACK_FILENAME);
    }

    private void enableInOptions(MinecraftClient client, String packName) {
        Path optionsFile = client.runDirectory.toPath().resolve("options.txt");
        if (!Files.exists(optionsFile)) return;

        try {
            String content = Files.readString(optionsFile);
            String entry = "file/" + packName;
            if (content.contains(entry)) return;

            String[] lines = content.split("\n");
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                if (line.startsWith("resourcePacks:")) {
                    String list = line.substring("resourcePacks:".length()).trim();
                    if (list.equals("[]") || list.isEmpty()) {
                        sb.append("resourcePacks:[\"").append(entry).append("\"]\n");
                    } else {
                        int close = list.lastIndexOf(']');
                        sb.append("resourcePacks:")
                          .append(list, 0, close)
                          .append(",\"").append(entry).append("\"]\n");
                    }
                } else {
                    sb.append(line).append("\n");
                }
            }
            Files.writeString(optionsFile, sb.toString());
            LOGGER.info("[X-Ray Ultimate] Enabled in options.txt — please restart Minecraft.");
        } catch (IOException e) {
            LOGGER.error("[X-Ray Ultimate] Failed to update options.txt", e);
        }
    }
}
