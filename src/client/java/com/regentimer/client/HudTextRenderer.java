package com.regentimer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;

import java.util.function.Supplier;

final class HudTextRenderer {
    private static final int DIMMED_ALPHA = 128;

    private HudTextRenderer() {
    }

    static void render(GuiGraphicsExtractor context, HudSettings settings, Supplier<String> textSupplier) {
        Minecraft client = Minecraft.getInstance();
        if (!settings.enabled) {
            return;
        }
        if (client.gui.hud.isHidden() || client.player == null) {
            return;
        }

        boolean shouldDim = client.gui.screen() != null && !(client.gui.screen() instanceof ChatScreen);
        int color = shouldDim ? ((settings.textColor & 0x00FFFFFF) | (DIMMED_ALPHA << 24)) : settings.textColor;

        String text = textSupplier.get();
        int guiWidth = client.getWindow().getGuiScaledWidth();
        int guiHeight = client.getWindow().getGuiScaledHeight();
        int x = currentX(guiWidth, scaledWidth(client.font, text, settings.textScale), settings);
        int y = currentY(guiHeight, scaledHeight(client.font, settings.textScale), settings);

        drawScaled(context, client.font, text, x, y, color, settings.textScale);
    }

    static int scaledWidth(Font font, String text, float scale) {
        return Math.round(font.width(text) * scale);
    }

    static int scaledHeight(Font font, float scale) {
        return Math.round(font.lineHeight * scale);
    }

    static void drawScaled(GuiGraphicsExtractor context, Font font, String text, int x, int y, int color, float scale) {
        if (scale == 1.0f) {
            context.text(font, text, x, y, color, true);
            return;
        }
        context.pose().pushMatrix();
        context.pose().translate((float) x, (float) y);
        context.pose().scale(scale, scale);
        context.text(font, text, 0, 0, color, true);
        context.pose().popMatrix();
    }

    static int currentX(int screenWidth, int textWidth, HudSettings settings) {
        int gapX = (int) Math.round(settings.offsetXFraction * screenWidth);
        return settings.anchorRight ? (screenWidth - gapX - textWidth) : gapX;
    }

    static int currentY(int screenHeight, int textHeight, HudSettings settings) {
        int gapY = (int) Math.round(settings.offsetYFraction * screenHeight);
        return settings.anchorBottom ? (screenHeight - gapY - textHeight) : gapY;
    }
}
