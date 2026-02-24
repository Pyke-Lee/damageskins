package kr.pyke.damageskins.client.gui;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import kr.pyke.damageskins.DamageSkins;
import kr.pyke.damageskins.client.DamageSkinsClient;
import kr.pyke.damageskins.client.util.ClientUtil;
import kr.pyke.damageskins.data.DamageSkinData;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.network.packet.c2s.C2S_SelectDamageSkinPacket;
import kr.pyke.damageskins.registry.component.ModComponents;
import kr.pyke.damageskins.registry.component.skin.IDamageSkinComponent;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.browser.CefMessageRouter;
import org.cef.callback.CefQueryCallback;
import org.cef.handler.CefMessageRouterHandlerAdapter;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import java.util.Map;
import java.util.Objects;

public class DamageSkinWebScreen extends Screen {
    private MCEFBrowser browser;
    private final String uiUrl = "dskin://damageskins/index.html";
    private final Gson gson = new Gson();
    private final CefMessageRouterHandlerAdapter queryHandler = new CefMessageRouterHandlerAdapter() {
        @Override
        public boolean onQuery(CefBrowser browser, CefFrame frame, long queryId, String request, boolean persistent, CefQueryCallback callback) {
            if (request.startsWith("select_skin:")) {
                String skinId = request.substring("select_skin:".length());
                selectSkin(skinId);
                callback.success("Selected " + skinId);
                return true;
            }
            else if (request.equals("request_data")) {
                injectData();
                return true;
            }
            return false;
        }
    };

    public DamageSkinWebScreen() {
        super(Component.literal("Damage Skin Web Screen"));
    }

    @Override
    protected void init() {
        super.init();
        if (!MCEF.isInitialized()) {
            DamageSkins.LOGGER.error("MCEF is not initialized. Closing screen.");
            this.onClose();
            return;
        }
        if (browser == null) {
            browser = MCEF.createBrowser(uiUrl, true);
            resizeBrowser();
            CefMessageRouter router = DamageSkinsClient.getMessageRouter();
            if (router != null) {
                router.addHandler(queryHandler, true);
            }
        }
        else {
            resizeBrowser();
        }
    }

    private void resizeBrowser() {
        if (browser != null) {
            int pxWidth = Objects.requireNonNull(this.minecraft).getWindow().getWidth();
            int pxHeight = this.minecraft.getWindow().getHeight();
            browser.resize(pxWidth, pxHeight);
            double guiScale = this.minecraft.getWindow().getGuiScale();
            int scaledHeight = this.minecraft.getWindow().getGuiScaledHeight();
            String script = "if(window.updateScale) { window.updateScale(" + guiScale + ", " + scaledHeight + "); }";
            browser.loadURL("javascript:" + script);
        }
    }

    private void injectData() {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        double guiScale = Objects.requireNonNull(this.minecraft).getWindow().getGuiScale();
        int scaledHeight = this.minecraft.getWindow().getGuiScaledHeight();
        IDamageSkinComponent component = ModComponents.DAMAGE_SKIN_POUCH.get(player);
        Map<String, DamageSkinData> allSkins = DataLoader.getDamageSkins();
        JsonArray jsonArray = new JsonArray();
        for (String skinId : component.getSkins()) {
            DamageSkinData skin = allSkins.get(skinId);
            if (skin != null) {
                JsonObject json = new JsonObject();
                json.addProperty("id", skin.skinID());
                json.addProperty("name", skin.displayName());
                json.addProperty("texture", ClientUtil.textureToBase64(skin.texture()));
                json.addProperty("selected", skin.skinID().equals(component.getSelectedDamageSkin()));
                jsonArray.add(json);
            }
        }
        String scaleScript = "if(window.updateScale) { window.updateScale(" + guiScale + ", " + scaledHeight + "); }";
        String skinScript = "if(window.updateSkins) { window.updateSkins(" + gson.toJson(jsonArray) + "); }";
        browser.loadURL("javascript:" + scaleScript + skinScript);
    }

    private void selectSkin(String skinId) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(skinId);
        ClientPlayNetworking.send(C2S_SelectDamageSkinPacket.ID, buf);
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            ModComponents.DAMAGE_SKIN_POUCH.get(player).selectDamageSkin(skinId);
            injectData();
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        if (browser != null) {
            int textureId = browser.getRenderer().getTextureID();
            if (textureId != 0) {
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, textureId);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuilder();
                Matrix4f matrix4f = guiGraphics.pose().last().pose();
                bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                bufferBuilder.vertex(matrix4f, 0.0F, (float) this.height, 0.0F).uv(0.0F, 1.0F).endVertex();
                bufferBuilder.vertex(matrix4f, (float) this.width, (float) this.height, 0.0F).uv(1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(matrix4f, (float) this.width, 0.0F, 0.0F).uv(1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(matrix4f, 0.0F, 0.0F, 0.0F).uv(0.0F, 0.0F).endVertex();
                tesselator.end();
                RenderSystem.disableBlend();
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
        resizeBrowser();
    }

    @Override
    public void onClose() {
        if (browser != null) {
            CefMessageRouter router = DamageSkinsClient.getMessageRouter();
            if (router != null) {
                router.removeHandler(queryHandler);
            }
            browser.close();
            browser = null;
        }

        super.onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (browser != null) {
            double scale = Objects.requireNonNull(this.minecraft).getWindow().getGuiScale();
            browser.sendMousePress((int) (mouseX * scale), (int) (mouseY * scale), button);
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (browser != null) {
            double scale = Objects.requireNonNull(this.minecraft).getWindow().getGuiScale();
            browser.sendMouseRelease((int) (mouseX * scale), (int) (mouseY * scale), button);
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (browser != null) {
            double scale = Objects.requireNonNull(this.minecraft).getWindow().getGuiScale();
            browser.sendMouseMove((int) (mouseX * scale), (int) (mouseY * scale));
        }

        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (browser != null) {
            double scale = Objects.requireNonNull(this.minecraft).getWindow().getGuiScale();
            browser.sendMouseWheel((int) (mouseX * scale), (int) (mouseY * scale), amount, 0);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (browser != null) {
            browser.sendKeyPress(keyCode, (long) scanCode, modifiers);
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE || (Objects.requireNonNull(this.minecraft).options.keyInventory.matches(keyCode, scanCode))) {
            this.onClose();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (browser != null) {
            browser.sendKeyRelease(keyCode, (long) scanCode, modifiers);
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (browser != null) {
            browser.sendKeyTyped(codePoint, modifiers);
        }

        return super.charTyped(codePoint, modifiers);
    }
}