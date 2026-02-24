package kr.pyke.damageskins.data;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.io.IOException;
import java.util.Optional;

public record DamageSkinData(String skinID, String displayName, ResourceLocation texture, String creator, int width, int height) {
    public static DamageSkinData create(ResourceManager resourceManager, String skinID, String displayName, ResourceLocation texture, String creator) {
        int width = 0;
        int height = 0;

        try {
            Optional<Resource> resource = resourceManager.getResource(texture);
            if (resource.isPresent()) {
                try (InputStream is = resource.get().open()) {
                    NativeImage image = NativeImage.read(is);
                    width = image.getWidth();
                    height = image.getHeight();
                    image.close();
                }
            }
        }
        catch (IOException ignored) { }

        return new DamageSkinData(skinID, displayName, texture, creator, width, height);
    }
}