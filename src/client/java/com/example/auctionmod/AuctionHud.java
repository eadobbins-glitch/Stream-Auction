package com.example.auctionmod;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class AuctionHud {
    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        if (!Auction.hudVisible || (!Auction.active && !Auction.ended)) return;
        Font font = Minecraft.getInstance().font;
        var top = Auction.leaderboard();
        int rows = Math.min(top.size(), 5);
        int w = 150, h = 34 + rows * 11 + 4;
        int x = Auction.hudX, y = Auction.hudY;

        g.fill(x, y, x + w, y + h, 0xAA000000);
        g.text(font, "AUCTION: " + Auction.item, x + 4, y + 4, 0xFFFFD84A, true);
        String time = Auction.active ? Auction.clock(Auction.secondsLeft()) : "ENDED";
        g.text(font, "Time: " + time, x + 4, y + 15, Auction.active && Auction.secondsLeft() <= 10 ? 0xFFFF5555 : 0xFFFFFFFF, true);
        g.text(font, "Min bid: " + Auction.money(Auction.minBid), x + 4, y + 26, 0xFFAAAAAA, true);
        for (int i = 0; i < rows; i++) {
            var e = top.get(i);
            g.text(font, (i + 1) + ". " + e.getKey() + " " + Auction.money(e.getValue()), x + 4, y + 38 + i * 11,
                    i == 0 ? 0xFF55FF55 : 0xFFFFFFFF, true);
        }
    }
}
