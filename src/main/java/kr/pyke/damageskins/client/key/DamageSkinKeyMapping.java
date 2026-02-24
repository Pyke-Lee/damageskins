package kr.pyke.damageskins.client.key;

import com.cinemamod.mcef.MCEF;
import kr.pyke.client.PykeLibClient;
import kr.pyke.damageskins.client.gui.DamageSkinWebScreen;
import kr.pyke.util.constants.COLOR;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class DamageSkinKeyMapping {
    private static KeyMapping damageSkinKey;

    private static void bind() {
        damageSkinKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.damageskins.open",
            GLFW.GLFW_KEY_G,
            "category.damageskins.general"
        ));
    }

    public static void register() {
        bind();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (damageSkinKey.consumeClick()) {
                if (client.player != null) {
                    if (MCEF.isInitialized()) {
                        ScreenOpener.open(client);
                    }
                    else {
                        PykeLibClient.sendSystemMessage(COLOR.RED.getColor(), "웹 브라우저가 아직 초기화되지 않았습니다. 잠시 후 다시 시도해주세요.");
                    }
                }
            }
        });
    }

    private static class ScreenOpener {
        static void open(Minecraft client) {
            client.setScreen(new DamageSkinWebScreen());
        }
    }

    private DamageSkinKeyMapping() { }
}