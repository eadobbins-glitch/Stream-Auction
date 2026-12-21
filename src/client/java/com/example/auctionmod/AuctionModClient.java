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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AuctionModClient implements ClientModInitializer {
    private static boolean openPanel;
    private static KeyMapping panelKey;

    @Override
    public void onInitializeClient() {
        panelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.auctionmod.panel", 74 /* J */,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auctionmod", "main"))));

        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("auctionmod", "hud"), AuctionHud::render);

        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> { if (!overlay) Auction.onChat(msg.getString()); });
        ClientReceiveMessageEvents.CHAT.register((msg, signed, sender, params, ts) -> Auction.onChat(msg.getString()));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Auction.tick();
            if (panelKey.consumeClick()) openPanel = true;
            if (openPanel && mc.gui.screen() == null) { openPanel = false; mc.gui.setScreen(new AuctionScreen()); }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) -> dispatcher.register(
            ClientCommands.literal("auction")
                .then(ClientCommands.literal("panel").executes(c -> { openPanel = true; return 1; }))
                .then(ClientCommands.literal("start")
                    .then(ClientCommands.argument("seconds", IntegerArgumentType.integer(1))
                    .then(ClientCommands.argument("min", DoubleArgumentType.doubleArg(0))
                    .then(ClientCommands.argument("item", StringArgumentType.greedyString()).executes(c -> {
                        Auction.start(StringArgumentType.getString(c, "item"),
                                IntegerArgumentType.getInteger(c, "seconds"), DoubleArgumentType.getDouble(c, "min"));
                        c.getSource().sendFeedback(Component.literal("Auction started."));
                        return 1; })))))
                .then(ClientCommands.literal("addtime")
                    .then(ClientCommands.argument("seconds", IntegerArgumentType.integer()).executes(c -> {
                        Auction.addTime(IntegerArgumentType.getInteger(c, "seconds"));
                        c.getSource().sendFeedback(Component.literal("Time left: " + Auction.clock(Auction.secondsLeft())));
                        return 1; })))
                .then(ClientCommands.literal("end").executes(c -> { Auction.end(); return 1; }))
                .then(ClientCommands.literal("hud").executes(c -> { Auction.hudVisible = !Auction.hudVisible; return 1; }))
                .then(ClientCommands.literal("pos")
                    .then(ClientCommands.argument("x", IntegerArgumentType.integer(0))
                    .then(ClientCommands.argument("y", IntegerArgumentType.integer(0)).executes(c -> {
                        Auction.hudX = IntegerArgumentType.getInteger(c, "x");
                        Auction.hudY = IntegerArgumentType.getInteger(c, "y");
                        return 1; }))))
        ));
    }
}
