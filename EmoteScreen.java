package com.animmod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The animation menu (M). */
public class EmoteScreen extends Screen {

    public EmoteScreen() {
        super(Component.translatable("gui.animmod.title"));
    }

    @Override
    protected void init() {
        int count = Emotes.ALL.size();
        int bw = 92;
        int bh = 20;
        int gap = 4;
        int cols = Math.max(2, Math.min(6, (this.width - 20) / (bw + gap)));
        int rows = (count + cols - 1) / cols;
        int totalW = cols * (bw + gap) - gap;
        int x0 = (this.width - totalW) / 2;
        int y0 = 32;

        for (int i = 0; i < count; i++) {
            final int id = i;
            int x = x0 + (i % cols) * (bw + gap);
            int y = y0 + (i / cols) * (bh + gap);
            this.addRenderableWidget(Button.builder(
                    Component.translatable("emote.animmod." + Emotes.ALL.get(i).id()),
                    button -> {
                        ClientEmotes.startLocal(id);
                        this.onClose();
                    }).bounds(x, y, bw, bh).build());
        }

        int by = y0 + rows * (bh + gap) + 8;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.animmod.stop"),
                button -> {
                    ClientEmotes.stopLocal();
                    this.onClose();
                }).bounds(this.width / 2 - 124, by, 120, bh).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.animmod.close"),
                button -> this.onClose()).bounds(this.width / 2 + 4, by, 120, bh).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ClientModEvents.MENU_KEY.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
