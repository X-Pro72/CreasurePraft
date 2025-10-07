package com.sandymandy.pleasurecraft.mixins;

import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Mixin(PlayerSkinProvider.class)
public class PlayerSkinProviderMixin {

    private static final Identifier STEVE_TEXTURE = Identifier.of("pleasurecraft", "textures/player/steve.png");

    @Inject(
            method = "fetchSkinTextures(Ljava/util/UUID;Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;)Ljava/util/concurrent/CompletableFuture;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void replaceSlimSkinWithSteve(UUID uuid, MinecraftProfileTextures textures, CallbackInfoReturnable<CompletableFuture<SkinTextures>> cir) {
        CompletableFuture<SkinTextures> originalFuture = cir.getReturnValue();

        if (originalFuture != null) {
            CompletableFuture<SkinTextures> modifiedFuture = originalFuture.thenApply(skinTextures -> {
                if (skinTextures != null && skinTextures.model() == SkinTextures.Model.SLIM) {
                    // Replaces slim model and texture with wide and steve
                    return new SkinTextures(
                            STEVE_TEXTURE,
                            null, // Sets textureUrl to null for the custom texture
                            skinTextures.capeTexture(),
                            skinTextures.elytraTexture(),
                            SkinTextures.Model.WIDE,
                            skinTextures.secure()
                    );
                }
                return skinTextures;
            });

            cir.setReturnValue(modifiedFuture);
        }
    }
}

