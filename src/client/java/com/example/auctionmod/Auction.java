package com.example.auctionmod;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.regex.*;

/** All auction state. Viewers pay YOU; each payment adds to their bid total. */
public final class Auction {
    // The same payment messages the DonutSMP utility mod understands. First match wins.
    private static final String AMT = "(?<amount>[0-9][0-9.,]*[kmb]?)";
    private static final String PLR = "(?<player>\\.?[a-zA-Z0-9_]{2,16})";
    public static final List<Pattern> PAYMENT = List.of(
        Pattern.compile("(?i)you\\s+have\\s+received\\s+\\S*?\\s*" + AMT + "\\s+from\\s+" + PLR),
        Pattern.compile("(?i)you\\s+received\\s+\\S*?\\s*" + AMT + "\\s+from\\s+" + PLR),
        Pattern.compile("(?i)" + PLR + "\\s+has\\s+paid\\s+you\\s+\\S*?\\s*" + AMT),
        Pattern.compile("(?i)" + PLR + "\\s+paid\\s+you\\s+\\S*?\\s*" + AMT)
    );

    public static boolean active, ended;
    public static String item = "";
    public static long endMillis;
    public static double minBid;
    public static double worth;   // what the item is worth (you type it); 0 = hidden
    public static final Map<String, Double> totals = new HashMap<>();
    public static String lastPayer = "";
    public static double lastAmount;

    // HUD position / visibility
    public static int hudX = 6, hudY = 6;
    public static boolean hudVisible = true;

    public static void start(String name, int seconds, double min) {
        totals.clear();
        lastPayer = ""; lastAmount = 0;
        item = name; minBid = min; active = true; ended = false;
        endMillis = System.currentTimeMillis() + seconds * 1000L;
    }

    /** Starts an auction and puts a stool in front of you holding the item in your hand. */
    public static void startFromPlayer(String nameOrBlank, int seconds, double min, double worthAmount) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack hand = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        String name = (nameOrBlank == null || nameOrBlank.isBlank())
                ? (hand.isEmpty() ? "Item" : hand.getHoverName().getString())
                : nameOrBlank;
        start(name, seconds, min);
        worth = worthAmount;
        Stool.place(mc, hand);
    }

    /** Adds (or with a negative number, removes) seconds from the running auction. */
    public static void addTime(int seconds) {
        if (!active) return;
        endMillis += seconds * 1000L;
        tick();
    }

    public static void end() { if (active) { active = false; ended = true; } }

    public static void tick() {
        if (active && System.currentTimeMillis() >= endMillis) end();
    }

    public static long secondsLeft() {
        return active ? Math.max(0, (endMillis - System.currentTimeMillis() + 999) / 1000) : 0;
    }

    public static void onChat(String text) {
        if (!active || text == null) return;
        for (Pattern p : PAYMENT) {
            Matcher m = p.matcher(text);
            if (!m.find()) continue;
            Double amount = parseMoney(m.group("amount"));
            if (amount == null) return;
            String player = m.group("player");
            totals.merge(player, amount, Double::sum);
            lastPayer = player;
            lastAmount = amount;
            return;
        }
    }

    /** Reads amounts like 500, 1.5k, 500k, 1m, 2b, $1,000. Returns null if it can't. */
    public static Double parseMoney(String raw) {
        if (raw == null) return null;
        String s = raw.trim().toLowerCase().replace(",", "").replace("$", "");
        if (s.isEmpty()) return null;
        double mult = 1;
        if (s.endsWith("k")) { mult = 1e3; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("m")) { mult = 1e6; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("b")) { mult = 1e9; s = s.substring(0, s.length() - 1); }
        while (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        try { return Double.parseDouble(s) * mult; } catch (NumberFormatException e) { return null; }
    }

    /** Only players whose total reaches the minimum appear on the leaderboard. */
    public static List<Map.Entry<String, Double>> leaderboard() {
        List<Map.Entry<String, Double>> out = new ArrayList<>();
        for (var e : totals.entrySet()) if (e.getValue() >= minBid) out.add(e);
        out.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return out;
    }

    public static String money(double v) {
        if (v >= 1e9) return String.format("$%.2fB", v / 1e9);
        if (v >= 1e6) return String.format("$%.2fM", v / 1e6);
        if (v >= 1e3) return String.format("$%.1fK", v / 1e3);
        return String.format("$%.0f", v);
    }

    public static String clock(long s) { return String.format("%d:%02d", s / 60, s % 60); }
}
