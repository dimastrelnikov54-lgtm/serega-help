package dev.serega;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Клавиши меняются в Настройки → Управление (раздел "Разное"). */
public class Keys implements ClientModInitializer {
    public static KeyMapping menu, bigMap, addPoint, showPoints;

    @Override
    public void onInitializeClient() {
        menu = register("Серега: меню", GLFW.GLFW_KEY_RIGHT_SHIFT);
        bigMap = register("Серега: большая карта", GLFW.GLFW_KEY_M);
        addPoint = register("Серега: поставить метку", GLFW.GLFW_KEY_B);
        showPoints = register("Серега: показать/скрыть метки", GLFW.GLFW_KEY_N);
    }

    private static KeyMapping register(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, KeyMapping.Category.MISC));
    }
}
