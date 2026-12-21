package com.example.auctionmod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Move the bid box: drag it with the mouse, or use the arrow buttons. */
public final class HudMoveScreen extends Screen {
    private boolean dragging, wasDown;
    private int grabX, grabY;

    public HudMoveScreen() { super(Component.literal("Move bid box")); }

    @Override
    protected void init() {
        int cx = this.width / 2, by = this.height - 60;
        addRenderableWidget(Button.builder(Component.literal("Up"), b -> nudge(0, -10))
                .bounds(cx - 20, by - 24, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Left"), b -> nudge(-10, 0))
                .bounds(cx - 64, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Down"), b -> nudge(0, 10))
                .bounds(cx - 20, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Right"), b -> nudge(10, 0))
                .bounds(cx + 24, by, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(cx - 30, by + 26, 60, 20).build());
    }

    private void nudge(int dx, int dy) {
        Auction.hudX = Math.max(0, Math.min(Auction.hudX + dx, this.width - AuctionHud.boxW));
        Auction.hudY = Math.max(0, Math.min(Auction.hudY + dy, this.height - AuctionHud.boxH));
        AuctionConfig.save();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // leave the world visible so you can see where the box will sit
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        boolean down = this.minecraft.mouseHandler.isLeftPressed();
        int w = AuctionHud.boxW, h = AuctionHud.boxH;
        if (down && !wasDown && mouseX >= Auction.hudX && mouseX <= Auction.hudX + w
                && mouseY >= Auction.hudY && mouseY <= Auction.hudY + h) {
            dragging = true;
            grabX = mouseX - Auction.hudX;
            grabY = mouseY - Auction.hudY;
        }
        if (!down) dragging = false;
        if (dragging) {
            Auction.hudX = Math.max(0, Math.min(mouseX - grabX, this.width - w));
            Auction.hudY = Math.max(0, Math.min(mouseY - grabY, this.height - h));
        }
        wasDown = down;

        AuctionHud.draw(g, Auction.hudX, Auction.hudY, true);
        int x = Auction.hudX, y = Auction.hudY, c = dragging ? 0xFF55FF55 : 0xFFFFD84A;
        g.fill(x - 1, y - 1, x + w + 1, y, c);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
        g.fill(x - 1, y, x, y + h, c);
        g.fill(x + w, y, x + w + 1, y + h, c);

        String hint = "Drag the box, or use the arrow buttons. Click Done when finished.";
        g.text(this.font, hint, (this.width - this.font.width(hint)) / 2, 8, 0xFFFFFFFF, true);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        AuctionConfig.save();
        super.onClose();
    }
}
