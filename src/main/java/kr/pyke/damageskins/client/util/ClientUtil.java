package kr.pyke.damageskins.client.util;

import kr.pyke.damageskins.DamageSkins;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.Base64;
import java.util.Optional;

public class ClientUtil {
    private ClientUtil() { }

    public static String textureToBase64(ResourceLocation resourceLocation) {
        try {
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(resourceLocation);
            if (resource.isEmpty()) { return ""; }

            try (InputStream stream = resource.get().open()) {
                byte[] bytes = stream.readAllBytes();

                return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
            }
        }
        catch (Exception e) {
            DamageSkins.LOGGER.error("Failed to load texture at {}", resourceLocation, e);
            return "";
        }
    }
}
