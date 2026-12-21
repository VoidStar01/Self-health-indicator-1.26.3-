package com.regentimer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class RegenPositionScreen extends Screen {
    private static final int PADDING = 4;
    private static final int SNAP_THRESHOLD = 2;
    private static final int GUIDE_COLOR = 0xFFFF5555;

    private final Screen parent;
    private final HudSettings settings;
    private final Supplier<String> textSupplier;
    private final HudSettings other;
    private final Supplier<String> otherTextSupplier;

    private boolean dragging = false;
    private boolean snappedX = false;
    private boolean snappedY = false;
    private double grabOffsetX;
    private double grabOffsetY;

    public RegenPositionScreen(
            Screen parent,
            HudSettings settings,
            Supplier<String> textSupplier,
            HudSettings other,
            Supplier<String> otherTextSupplier
    ) {
        super(Component.literal("Drag the box to position the HUD, then click Done"));
        this.parent = parent;
        this.settings = settings;
        this.textSupplier = textSupplier;
        this.other = other;
        this.otherTextSupplier = otherTextSupplier;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(
                Button.builder(Component.literal("Done"), button -> this.onClose())
                        .bounds(this.width / 2 - 100, this.height - 30, 200, 20)
                        .build()
        );
    }

    @Override
    public void onClose() {
        RegenConfig.get().save();
        this.minecraft.gui.setScreen(this.parent);
    }

    private int textWidth() {
        return HudTextRenderer.scaledWidth(this.font, this.textSupplier.get(), this.settings.textScale);
    }

    private int textHeight() {
        return HudTextRenderer.scaledHeight(this.font, this.settings.textScale);
    }

    private int otherWidth() {
        return HudTextRenderer.scaledWidth(this.font, this.otherTextSupplier.get(), this.other.textScale);
    }

    private int otherHeight() {
        return HudTextRenderer.scaledHeight(this.font, this.other.textScale);
    }

    private int otherX() {
        return HudTextRenderer.currentX(this.width, this.otherWidth(), this.other);
    }

    private int otherY() {
        return HudTextRenderer.currentY(this.height, this.otherHeight(), this.other);
    }

    private int currentX() {
        return HudTextRenderer.currentX(this.width, this.textWidth(), this.settings);
    }

    private int currentY() {
        return HudTextRenderer.currentY(this.height, this.textHeight(), this.settings);
    }

    private boolean isOverBox(double mouseX, double mouseY) {
        int x = this.currentX() - PADDING;
        int y = this.currentY() - PADDING;
        int w = this.textWidth() + PADDING * 2;
        int h = this.textHeight() + PADDING * 2;
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1 && this.isOverBox(event.x(), event.y())) {
            this.dragging = true;
            this.grabOffsetX = event.x() - this.currentX();
            this.grabOffsetY = event.y() - this.currentY();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragging) {
            int w = this.textWidth();
            int h = this.textHeight();
            int maxX = Math.max(0, this.width - w);
            int maxY = Math.max(0, this.height - h);

            int newX = (int) Math.round(clamp(event.x() - this.grabOffsetX, 0.0, maxX));
            int newY = (int) Math.round(clamp(event.y() - this.grabOffsetY, 0.0, maxY));

            int snappedNewX = snap(newX, w, this.otherX(), this.otherWidth());
            int snappedNewY = snap(newY, h, this.otherY(), this.otherHeight());
            this.snappedX = snappedNewX != newX;
            this.snappedY = snappedNewY != newY;
            newX = snappedNewX;
            newY = snappedNewY;

            this.settings.anchorRight = (newX + w / 2.0) > (this.width / 2.0);
            this.settings.anchorBottom = (newY + h / 2.0) > (this.height / 2.0);

            int gapX = this.settings.anchorRight ? (this.width - newX - w) : newX;
            int gapY = this.settings.anchorBottom ? (this.height - newY - h) : newY;

            this.settings.offsetXFraction = this.width > 0 ? ((double) gapX / this.width) : 0.0;
            this.settings.offsetYFraction = this.height > 0 ? ((double) gapY / this.height) : 0.0;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    private static int snap(int pos, int size, int otherPos, int otherSize) {
        int end = pos + size;
        int center = pos + size / 2;
        int otherEnd = otherPos + otherSize;
        int otherCenter = otherPos + otherSize / 2;

        if (Math.abs(pos - otherPos) <= SNAP_THRESHOLD) {
            return otherPos;
        }
        if (Math.abs(end - otherEnd) <= SNAP_THRESHOLD) {
            return otherEnd - size;
        }
        if (Math.abs(center - otherCenter) <= SNAP_THRESHOLD) {
            return otherCenter - size / 2;
        }
        return pos;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.dragging = false;
        this.snappedX = false;
        this.snappedY = false;
        return super.mouseReleased(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(context, mouseX, mouseY, partialTick);

        int ox = this.otherX();
        int oy = this.otherY();
        int ow = this.otherWidth();
        int oh = this.otherHeight();
        context.fill(ox - PADDING, oy - PADDING, ox + ow + PADDING, oy + oh + PADDING, 0x60222222);
        HudTextRenderer.drawScaled(context, this.font, this.otherTextSupplier.get(), ox, oy, this.other.textColor, this.other.textScale);

        int x = this.currentX();
        int y = this.currentY();
        int w = this.textWidth();
        int h = this.textHeight();

        if (this.dragging && (this.snappedX || this.snappedY)) {
            if (this.snappedX) {
                context.fill(x + w / 2, 0, x + w / 2 + 1, this.height, GUIDE_COLOR);
            }
            if (this.snappedY) {
                context.fill(0, y + h / 2, this.width, y + h / 2 + 1, GUIDE_COLOR);
            }
        }

        context.fill(
                x - PADDING,
                y - PADDING,
                x + w + PADDING,
                y + h + PADDING,
                this.dragging ? 0xA0227722 : 0xA0222222
        );
        HudTextRenderer.drawScaled(context, this.font, this.textSupplier.get(), x, y, this.settings.textColor, this.settings.textScale);
        context.centeredText(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
    }
}
