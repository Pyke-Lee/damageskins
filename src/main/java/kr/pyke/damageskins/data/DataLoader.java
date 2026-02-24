package kr.pyke.damageskins.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import kr.pyke.damageskins.DamageSkins;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class DataLoader implements SimpleSynchronousResourceReloadListener {
    public static final DataLoader INSTANCE = new DataLoader();
    private static final ResourceLocation ID = new ResourceLocation(DamageSkins.MOD_ID, "damageskins");
    private static final String SKINS_FOLDER = "skins";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final Map<String, DamageSkinData> DAMAGE_SKINS = new HashMap<>();

    @Override
    public ResourceLocation getFabricId() { return ID; }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        DAMAGE_SKINS.clear();
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(SKINS_FOLDER, path -> path.getPath().endsWith(".json"));

        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();
            Resource resource = entry.getValue();

            try (InputStream stream = resource.open()) {
                JsonObject json = GSON.fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), JsonObject.class);

                String path = resourceLocation.getPath();
                String filename = path.substring(path.lastIndexOf('/') + 1, path.lastIndexOf('.'));

                parseSkin(resourceManager, json, filename);
            }
            catch (Exception e) { DamageSkins.LOGGER.error("Failed to load Damage Skin: {}", resourceLocation, e); }
        }

        DamageSkins.LOGGER.info("Loaded {} Damage Skins: {}", DAMAGE_SKINS.size(), DAMAGE_SKINS.keySet());
    }

    private void parseSkin(ResourceManager resourceManager, JsonObject json, String skinID) {
        String displayName = GsonHelper.getAsString(json, "displayname", "Unknown Skin");
        String texturePath = GsonHelper.getAsString(json, "texture", "default.png");
        String creator = GsonHelper.getAsString(json, "creator", "Unknown Creator");

        ResourceLocation textureLocation;
        if (texturePath.contains(":")) { textureLocation = new ResourceLocation(texturePath); }
        else { textureLocation = new ResourceLocation(DamageSkins.MOD_ID, "textures/skin/" + texturePath); }

        DamageSkinData skinData = DamageSkinData.create(resourceManager, skinID, displayName, textureLocation, creator);
        DAMAGE_SKINS.put(skinID, skinData);
    }

    public static Map<String, DamageSkinData> getDamageSkins() { return DAMAGE_SKINS; }
    public static DamageSkinData getDamageSkin(String skinID) { return DAMAGE_SKINS.get(skinID); }

    public static void clearSkins() { DAMAGE_SKINS.clear(); }
    public static void addSkin(String skinID, DamageSkinData skinData) { DAMAGE_SKINS.put(skinID, skinData); }

    public static CompletableFuture<Suggestions> suggest(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        try {
            if (!DAMAGE_SKINS.isEmpty()) {
                DAMAGE_SKINS.keySet().forEach(builder::suggest);
            }
        }
        catch (Exception ignored) { }

        return builder.buildFuture();
    }
}