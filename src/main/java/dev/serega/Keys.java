package dev.serega;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Клавиши меняются в Настройки → Управление (раздел "Разное"). */
public class Keys implements ClientModInitializer {
    public static KeyMapping menu, bigMap, addPoint, showPoints, calc, shulker;

    @Override
    public void onInitializeClient() {
        shulker = register("Zippersoft: таймер шалкера", GLFW.GLFW_KEY_J);
        calc = register("Zippersoft: калькулятор", GLFW.GLFW_KEY_K);
        menu = register("Zippersoft: меню", GLFW.GLFW_KEY_RIGHT_SHIFT);
        bigMap = register("Zippersoft: большая карта", GLFW.GLFW_KEY_M);
        addPoint = register("Zippersoft: поставить метку", GLFW.GLFW_KEY_B);
        showPoints = register("Zippersoft: показать/скрыть метки", GLFW.GLFW_KEY_N);
    }

    private static KeyMapping register(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, KeyMapping.Category.MISC));
    }
}
