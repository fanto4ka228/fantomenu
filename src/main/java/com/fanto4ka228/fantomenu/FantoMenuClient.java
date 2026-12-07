package com.fanto4ka228.fantomenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Arm;
import org.lwjgl.glfw.GLFW;

public class FantoMenuClient implements ClientModInitializer {
    private static final String CATEGORY = "category.fantomenu";

    public static KeyBinding openMenuKey;
    public static KeyBinding swapHandKey;

    @Override
    public void onInitializeClient() {
        FantoConfig.load();

        // Оба бинда появятся в настройках управления, в разделе "Fanto Menu"
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fantomenu.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        swapHandKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fantomenu.swap_hand", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        while (openMenuKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new FantoMenuScreen());
            }
        }

        // Нажатия считываются всегда, чтобы не копились, пока функция выключена
        while (swapHandKey.wasPressed()) {
            if (FantoConfig.swapEnabled && client.player != null) {
                swapHand(client);
            }
        }
    }

    private void swapHand(MinecraftClient client) {
        Arm current = client.options.getMainArm().getValue();
        client.options.getMainArm().setValue(current == Arm.RIGHT ? Arm.LEFT : Arm.RIGHT);
        // Сохраняет настройки и отправляет новую руку на сервер
        client.options.write();
    }
}
