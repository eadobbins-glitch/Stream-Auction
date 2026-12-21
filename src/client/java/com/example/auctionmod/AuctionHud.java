package com.example.auctionmod;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;
import java.util.Map;

public final class AuctionHud {
    public static int boxW = 160, boxH = 70;

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        if (!Auction.hudVisible || (!Auction.active && !Auction.ended)) return;
        draw(g, Auction.hudX, Auction.hudY, false);
    }

    /** preview = true shows sample data when no auction is running (used by the move screen). */
    public static void draw(GuiGraphicsExtractor g, int x, int y, boolean preview) {
        Font font = Minecraft.getInstance().font;
        boolean sample = preview && !Auction.active && !Auction.ended;
        String item = sample ? "Preview Item" : Auction.item;
        List<Map.Entry<String, Double>> top = sample
                ? List.of(Map.entry("Player1", 50000.0), Map.entry("Player2", 25000.0))
                : Auction.leaderboard();
        double min = sample ? 1000 : Auction.minBid;
        double worth = sample ? 2_500_000 : Auction.worth;
        boolean live = sample || Auction.active;

        int rows = Math.min(top.size(), 5);
        boolean hasLast = !sample && !Auction.lastPayer.isEmpty();
        boolean hasWorth = worth > 0;
        int lines = 4 + (hasWorth ? 1 : 0) + Math.max(rows, 1) + (hasLast ? 1 : 0);
        int w = 160, h = 8 + lines * 11;
        boxW = w; boxH = h;

        g.fill(x, y, x + w, y + h, 0xAA000000);
        int ly = y + 4;
        g.text(font, "AUCTION: " + item, x + 4, ly, 0xFFFFD84A, true); ly += 11;
        if (hasWorth) {
            g.text(font, "Worth: " + Auction.money(worth), x + 4, ly, 0xFF55FFFF, true); ly += 11;
        }
        String time = sample ? "2:00" : (Auction.active ? Auction.clock(Auction.secondsLeft()) : "ENDED");
        int timeColor = live && !sample && Auction.secondsLeft() <= 10 ? 0xFFFF5555 : 0xFFFFFFFF;
        g.text(font, "Time: " + time, x + 4, ly, timeColor, true); ly += 11;
        g.text(font, "Min bid: " + Auction.money(min), x + 4, ly, 0xFFAAAAAA, true); ly += 11;
        g.text(font, "-- Leaderboard --", x + 4, ly, 0xFFFFD84A, true); ly += 11;

        if (rows == 0) {
            g.text(font, "No bids yet", x + 4, ly, 0xFF888888, true); ly += 11;
        }
        for (int i = 0; i < rows; i++) {
            var e = top.get(i);
            g.text(font, (i + 1) + ". " + e.getKey() + "  " + Auction.money(e.getValue()), x + 4, ly,
                    i == 0 ? 0xFF55FF55 : 0xFFFFFFFF, true);
            ly += 11;
        }
        if (hasLast) {
            boolean below = Auction.totals.getOrDefault(Auction.lastPayer, 0.0) < Auction.minBid;
            g.text(font, "Last: " + Auction.lastPayer + " " + Auction.money(Auction.lastAmount)
                    + (below ? " (under min)" : ""), x + 4, ly, 0xFF8899AA, true);
        }
    }
}
