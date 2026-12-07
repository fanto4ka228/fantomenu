package com.fanto4ka228.fantomenu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FantoMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 116;

    private ButtonWidget toggleButton;
    private ButtonWidget bindButton;
    private boolean waitingForKey = false;

    public FantoMenuScreen() {
        super(Text.literal("by fanto4ka228"));
    }

    @Override
    protected void init() {
        int x = (width - PANEL_WIDTH) / 2 + 10;
        int y = (height - PANEL_HEIGHT) / 2;
        int w = PANEL_WIDTH - 20;

        toggleButton = addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            FantoConfig.swapEnabled = !FantoConfig.swapEnabled;
            FantoConfig.save();
            updateLabels();
        }).dimensions(x, y + 30, w, 20).build());

        bindButton = addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            waitingForKey = true;
            updateLabels();
        }).dimensions(x, y + 56, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(x, y + 86, w, 20).build());

        updateLabels();
    }

    private void updateLabels() {
        toggleButton.setMessage(Text.translatable("menu.fantomenu.swap",
                Text.translatable(FantoConfig.swapEnabled ? "options.on" : "options.off")));

        Text keyName = waitingForKey
                ? Text.translatable("menu.fantomenu.press_key")
                : FantoMenuClient.swapHandKey.getBoundKeyLocalizedText();
        bindButton.setMessage(Text.translatable("menu.fantomenu.bind", keyName));
    }

    private void setSwapKey(InputUtil.Key key) {
        FantoMenuClient.swapHandKey.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        client.options.write();
        waitingForKey = false;
        updateLabels();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                updateLabels();
            } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
                setSwapKey(InputUtil.UNKNOWN_KEY);
            } else {
                setSwapKey(InputUtil.fromKeyCode(keyCode, scanCode));
            }
            return true;
        }

        // Повторное нажатие бинда меню закрывает его
        if (FantoMenuClient.openMenuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Позволяет назначить кнопку мыши
        if (waitingForKey) {
            setSwapKey(InputUtil.Type.MOUSE.createFromCode(button));
            return true;
        }
        if (FantoMenuClient.openMenuKey.matchesMouse(button)) {
            close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;
        context.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xE0101018);
        context.drawBorder(x, y, PANEL_WIDTH, PANEL_HEIGHT, 0xFF8B5CF6);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 11, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
