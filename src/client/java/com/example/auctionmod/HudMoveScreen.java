package com.example.auctionmod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Drag the bid box wherever you want it. Press Esc to finish. */
public final class HudMoveScreen extends Screen {
    private boolean dragging, wasDown;
    private int grabX, grabY;

    public HudMoveScreen() { super(Component.literal("Move bid box")); }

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

        String hint = "Drag the box where you want it. Press Esc when done.";
        g.text(this.font, hint, (this.width - this.font.width(hint)) / 2, this.height - 24, 0xFFFFFFFF, true);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        AuctionConfig.save();
        super.onClose();
    }
}
