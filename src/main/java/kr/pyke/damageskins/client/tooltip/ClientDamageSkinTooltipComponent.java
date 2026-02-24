package kr.pyke.damageskins.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import kr.pyke.damageskins.data.DamageSkinData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;

public class ClientDamageSkinTooltipComponent implements ClientTooltipComponent {
    private final DamageSkinData damageSkinData;

    public ClientDamageSkinTooltipComponent(DamageSkinTooltipData tooltipData) {
        this.damageSkinData = tooltipData.damageSkinData();
    }

    @Override public int getHeight() { return 24; }
    @Override public int getWidth(Font font) { return 100; }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        if (damageSkinData == null) { return; }

        int width = 100;
        int height = 16;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, damageSkinData.texture());

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        graphics.blit(damageSkinData.texture(), x, y, 0, 0, width, height, width, height);

        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
