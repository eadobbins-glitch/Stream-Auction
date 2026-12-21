package com.example.auctionmod;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class AuctionModClient implements ClientModInitializer {
    private static boolean openPanel, openMove;
    private static KeyMapping panelKey;

    private static void badAmount(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource src) {
        src.sendFeedback(Component.literal("Couldn't read that amount. Try 500k or 1m."));
    }

    @Override
    public void onInitializeClient() {
        AuctionConfig.load();

        panelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.auctionmod.panel", 74 /* J */,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auctionmod", "main"))));

        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("auctionmod", "hud"), AuctionHud::render);

        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> { if (!overlay) Auction.onChat(msg.getString()); });
        ClientReceiveMessageEvents.CHAT.register((msg, signed, sender, params, ts) -> Auction.onChat(msg.getString()));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Auction.tick();
            Stool.tick(mc);
            if (panelKey.consumeClick()) openPanel = true;
            if (mc.gui.screen() == null) {
                if (openPanel) { openPanel = false; mc.gui.setScreen(new AuctionScreen()); }
                else if (openMove) { openMove = false; mc.gui.setScreen(new HudMoveScreen()); }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) -> dispatcher.register(
            ClientCommands.literal("auction")
                .then(ClientCommands.literal("panel").executes(c -> { openPanel = true; return 1; }))
                .then(ClientCommands.literal("move").executes(c -> { openMove = true; return 1; }))
                .then(ClientCommands.literal("start")
                    .then(ClientCommands.argument("seconds", IntegerArgumentType.integer(1))
                    .then(ClientCommands.argument("min", StringArgumentType.word())
                        .executes(c -> {
                            Double min = Auction.parseMoney(StringArgumentType.getString(c, "min"));
                            if (min == null) { badAmount(c.getSource()); return 0; }
                            Auction.startFromPlayer("", IntegerArgumentType.getInteger(c, "seconds"), min, 0);
                            return 1; })
                    .then(ClientCommands.argument("item", StringArgumentType.greedyString()).executes(c -> {
                        Double min = Auction.parseMoney(StringArgumentType.getString(c, "min"));
                        if (min == null) { badAmount(c.getSource()); return 0; }
                        Auction.startFromPlayer(StringArgumentType.getString(c, "item"),
                                IntegerArgumentType.getInteger(c, "seconds"), min, 0);
                        return 1; })))))
                .then(ClientCommands.literal("worth")
                    .then(ClientCommands.argument("amount", StringArgumentType.word()).executes(c -> {
                        Double w = Auction.parseMoney(StringArgumentType.getString(c, "amount"));
                        if (w == null) { badAmount(c.getSource()); return 0; }
                        Auction.worth = w;
                        return 1; })))
                .then(ClientCommands.literal("addtime")
                    .then(ClientCommands.argument("seconds", IntegerArgumentType.integer()).executes(c -> {
                        Auction.addTime(IntegerArgumentType.getInteger(c, "seconds"));
                        c.getSource().sendFeedback(Component.literal("Time left: " + Auction.clock(Auction.secondsLeft())));
                        return 1; })))
                .then(ClientCommands.literal("end").executes(c -> { Auction.end(); return 1; }))
                .then(ClientCommands.literal("hud").executes(c -> {
                    Auction.hudVisible = !Auction.hudVisible; AuctionConfig.save(); return 1; }))
                .then(ClientCommands.literal("stool")
                    .executes(c -> {
                        Minecraft mc = Minecraft.getInstance();
                        Stool.place(mc, mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY);
                        return 1; })
                    .then(ClientCommands.literal("off").executes(c -> { Stool.remove(); return 1; })))
        ));
    }
}
