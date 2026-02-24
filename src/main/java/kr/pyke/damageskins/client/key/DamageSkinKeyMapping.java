package kr.pyke.damageskins.client.key;

import kr.pyke.damageskins.client.gui.DamageSkinScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class DamageSkinKeyMapping {
    private static KeyMapping damageSkinKey;

    static private void bind() {
        damageSkinKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.damageskins.open", GLFW.GLFW_KEY_G, "category.damageskins.general"));
    }

    static public void register() {
        bind();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (damageSkinKey.consumeClick()) {
                if (null != client.player) {
                    client.setScreen(DamageSkinScreen.create());
                }
            }
        });
    }

    private DamageSkinKeyMapping() { }
}
