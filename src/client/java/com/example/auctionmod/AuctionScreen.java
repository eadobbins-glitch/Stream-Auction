package com.example.auctionmod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Panel: start an auction, add time, move the bid box, place the stool. Open with /auction panel or J. */
public final class AuctionScreen extends Screen {
    private static String lastMin = "1k", lastWorth = "";
    private EditBox itemBox, secBox, minBox, worthBox, addBox;

    public AuctionScreen() { super(Component.literal("Auction")); }

    @Override
    protected void init() {
        int cx = this.width / 2, y = this.height / 2 - 70;

        itemBox = new EditBox(this.font, cx - 100, y, 200, 18, Component.literal("Item"));
        itemBox.setHint(Component.literal("Item name (blank = item in your hand)"));
        addRenderableWidget(itemBox);

        secBox = new EditBox(this.font, cx - 100, y + 24, 60, 18, Component.literal("Seconds"));
        secBox.setValue("120");
        addRenderableWidget(secBox);

        minBox = new EditBox(this.font, cx - 36, y + 24, 64, 18, Component.literal("Min bid"));
        minBox.setValue(lastMin);
        minBox.setHint(Component.literal("e.g. 500k"));
        addRenderableWidget(minBox);

        worthBox = new EditBox(this.font, cx + 32, y + 24, 68, 18, Component.literal("Worth"));
        worthBox.setValue(lastWorth);
        worthBox.setHint(Component.literal("e.g. 2m"));
        addRenderableWidget(worthBox);

        addRenderableWidget(Button.builder(Component.literal("Start auction"), b -> {
            lastMin = minBox.getValue();
            lastWorth = worthBox.getValue();
            Double min = Auction.parseMoney(minBox.getValue());
            Double worth = Auction.parseMoney(worthBox.getValue());
            Auction.startFromPlayer(itemBox.getValue(), parseInt(secBox.getValue(), 120),
                    min == null ? 0 : min, worth == null ? 0 : worth);
        }).bounds(cx - 100, y + 48, 95, 20).build());

        addRenderableWidget(Button.builder(Component.literal("End auction"), b -> Auction.end())
                .bounds(cx + 5, y + 48, 95, 20).build());

        // ---- Add time ----
        int ay = y + 90;
        int[] secs = {30, 60, 300};
        String[] names = {"+30s", "+1m", "+5m"};
        for (int i = 0; i < 3; i++) {
            final int s = secs[i];
            addRenderableWidget(Button.builder(Component.literal(names[i]), b -> Auction.addTime(s))
                    .bounds(cx - 100 + i * 68, ay, 64, 20).build());
        }
        addBox = new EditBox(this.font, cx - 100, ay + 26, 95, 18, Component.literal("Custom seconds"));
        addBox.setValue("45");
        addRenderableWidget(addBox);
        addRenderableWidget(Button.builder(Component.literal("Add custom time"), b ->
                Auction.addTime(parseInt(addBox.getValue(), 0))).bounds(cx + 5, ay + 25, 95, 20).build());

        // ---- Extras ----
        addRenderableWidget(Button.builder(Component.literal("Move bid box"), b ->
                this.minecraft.gui.setScreen(new HudMoveScreen())).bounds(cx - 100, ay + 52, 95, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Place stool"), b -> {
            var mc = this.minecraft;
            Stool.place(mc, mc.player != null ? mc.player.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY);
        }).bounds(cx + 5, ay + 52, 95, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2, y = this.height / 2 - 70;
        g.text(this.font, "Auction panel", cx - 100, y - 14, 0xFFFFD84A, true);
        g.text(this.font, "Seconds", cx - 100, y + 14, 0xFFAAAAAA, false);
        g.text(this.font, "Min bid", cx - 36, y + 14, 0xFFAAAAAA, false);
        g.text(this.font, "Item worth", cx + 32, y + 14, 0xFFAAAAAA, false);
        String t = Auction.active ? "Time left: " + Auction.clock(Auction.secondsLeft()) : "No auction running";
        g.text(this.font, "Add time  -  " + t, cx - 100, y + 78, 0xFFFFFFFF, true);
    }

    private static int parseInt(String s, int d) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return d; } }
}
