package com.sandymandy.pleasurecraft.client.player;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public class SkinReplacer implements ClientTickEvents.EndTick {
    private static final Identifier STEVE_TEXTURE = Identifier.of("pleasurecraft", "textures/player/steve.png");
    private final Set<UUID> processedPlayers = new HashSet<>();

    @Override
    public void onEndTick(MinecraftClient client) {
        if (client.getNetworkHandler() != null) {
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                // check for if the player has been processed before
                if (!processedPlayers.contains(entry.getProfile().getId())) {
                    replaceSlimSkinInEntry(entry);
                }
            }
        }
    }

    private void replaceSlimSkinInEntry(PlayerListEntry entry) {
        try {
            SkinTextures currentSkin = entry.getSkinTextures();

            if (currentSkin != null && currentSkin.model() == SkinTextures.Model.SLIM) {
                System.out.println("Replacing slim skin for: " + entry.getProfile().getName());

                SkinTextures customSkin = new SkinTextures(
                        STEVE_TEXTURE,
                        null,
                        currentSkin.capeTexture(),
                        currentSkin.elytraTexture(),
                        SkinTextures.Model.WIDE,
                        currentSkin.secure()
                );

                setPlayerListEntrySkin(entry, customSkin);
                processedPlayers.add(entry.getProfile().getId());
            }
        } catch (Exception e) {
            System.out.println("an error occurred replacing skin of " + entry.getProfile().getName() + ": " + e.getMessage());
        }
    }

    private void setPlayerListEntrySkin(PlayerListEntry entry, SkinTextures skin) {
        try {
            Field texturesSupplierField = PlayerListEntry.class.getDeclaredField("texturesSupplier");
            texturesSupplierField.setAccessible(true);

            // creating a supplier that will return our custom skin
            Supplier<SkinTextures> customSupplier = () -> skin;

            // change the supplier
            texturesSupplierField.set(entry, customSupplier);

        } catch (NoSuchFieldException e) {
            System.out.println("texturesSupplier field was not found in PlayerListEntry");
        } catch (Exception e) {
            System.out.println("an error occurred while replacing texturesSupplier: " + e.getMessage());
        }
    }
}
