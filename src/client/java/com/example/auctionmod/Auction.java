package com.example.auctionmod;

import java.util.*;
import java.util.regex.*;

/** All auction state. Viewers pay YOU; each payment counts toward their bid total. */
public final class Auction {
    // Change this if DonutSMP's payment message looks different.
    // Group 1 = payer name, group 2 = amount, group 3 = optional K/M/B suffix.
    public static Pattern PAYMENT = Pattern.compile("(\\w{3,16}) paid you \\$([\\d,.]+)\\s*([KkMmBb]?)");

    public static boolean active, ended;
    public static String item = "";
    public static long endMillis;
    public static double minBid;
    public static final Map<String, Double> totals = new HashMap<>();
    public static String lastEvent = "";

    // HUD position / visibility
    public static int hudX = 6, hudY = 6;
    public static boolean hudVisible = true;

    public static void start(String name, int seconds, double min) {
        totals.clear();
        item = name; minBid = min; active = true; ended = false;
        endMillis = System.currentTimeMillis() + seconds * 1000L;
        lastEvent = "Auction started";
    }

    /** Adds (or with a negative number, removes) seconds from the running auction. */
    public static void addTime(int seconds) {
        if (!active) return;
        endMillis += seconds * 1000L;
        lastEvent = (seconds >= 0 ? "+" : "") + seconds + "s";
        tick();
    }

    public static void end() { if (active) { active = false; ended = true; lastEvent = "Auction ended"; } }

    public static void tick() {
        if (active && System.currentTimeMillis() >= endMillis) end();
    }

    public static long secondsLeft() {
        return active ? Math.max(0, (endMillis - System.currentTimeMillis() + 999) / 1000) : 0;
    }

    public static void onChat(String text) {
        if (!active) return;
        Matcher m = PAYMENT.matcher(text);
        if (!m.find()) return;
        double amount;
        try { amount = Double.parseDouble(m.group(2).replace(",", "")); } catch (NumberFormatException e) { return; }
        switch (m.group(3).toLowerCase()) {
            case "k" -> amount *= 1_000;
            case "m" -> amount *= 1_000_000;
            case "b" -> amount *= 1_000_000_000;
            default -> {}
        }
        totals.merge(m.group(1), amount, Double::sum);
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
