package com.example.auctionmod;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Remembers where you put the bid box. */
public final class AuctionConfig {
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("auctionmod.properties"); }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            Properties p = new Properties();
            p.load(r);
            Auction.hudX = Integer.parseInt(p.getProperty("hudX", "6"));
            Auction.hudY = Integer.parseInt(p.getProperty("hudY", "6"));
            Auction.hudVisible = Boolean.parseBoolean(p.getProperty("hudVisible", "true"));
        } catch (Exception ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hudX", String.valueOf(Auction.hudX));
        p.setProperty("hudY", String.valueOf(Auction.hudY));
        p.setProperty("hudVisible", String.valueOf(Auction.hudVisible));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Stream Auction");
        } catch (IOException ignored) { }
    }
}
