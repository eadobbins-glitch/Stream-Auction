package com.example.auctionmod;

import com.example.auctionmod.mixin.BlockDisplayInvoker;
import com.example.auctionmod.mixin.DisplayInvoker;
import com.example.auctionmod.mixin.ItemDisplayInvoker;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** A little client-side stool in front of you with the auction item floating on it. Only you see it (and your stream). */
public final class Stool {
    private static final List<Entity> parts = new ArrayList<>();
    private static int nextId = -2_100_000;

    public static boolean exists() { return !parts.isEmpty(); }

    public static void place(Minecraft mc, ItemStack item) {
        remove();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;

        double yaw = Math.toRadians(mc.player.getYRot());
        double x = mc.player.getX() - Math.sin(yaw) * 1.6;
        double y = mc.player.getY();
        double z = mc.player.getZ() + Math.cos(yaw) * 1.6;

        // stool: a log for the leg and a plank for the seat
        addBlock(level, Blocks.OAK_LOG, x, y, z, -0.15f, 0.0f, -0.15f, 0.3f, 0.42f, 0.3f);
        addBlock(level, Blocks.OAK_PLANKS, x, y, z, -0.3f, 0.42f, -0.3f, 0.6f, 0.08f, 0.6f);

        if (!item.isEmpty()) addItem(level, item.copy(), x, y + 0.5, z);
    }

    public static void remove() {
        for (Entity e : parts) if (!e.isRemoved()) e.discard();
        parts.clear();
    }

    /** Forget the stool if we changed world / server. */
    public static void tick(Minecraft mc) {
        if (!parts.isEmpty() && (mc.level == null || parts.get(0).level() != mc.level)) parts.clear();
    }

    private static void addBlock(ClientLevel level, Block block, double x, double y, double z,
                                 float tx, float ty, float tz, float sx, float sy, float sz) {
        Display.BlockDisplay d = new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY, level);
        d.setId(nextId--);
        d.setPos(x, y, z);
        d.setOldPosAndRot();
        ((BlockDisplayInvoker) (Object) d).auctionmod$setBlockState(block.defaultBlockState());
        ((DisplayInvoker) (Object) d).auctionmod$setTransformation(new Transformation(
                new Vector3f(tx, ty, tz), new Quaternionf(), new Vector3f(sx, sy, sz), new Quaternionf()));
        level.addEntity(d);
        d.tick();
        parts.add(d);
    }

    private static void addItem(ClientLevel level, ItemStack stack, double x, double y, double z) {
        Display.ItemDisplay d = new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, level);
        d.setId(nextId--);
        d.setPos(x, y, z);
        d.setOldPosAndRot();
        ((ItemDisplayInvoker) (Object) d).auctionmod$setItemStack(stack);
        ((DisplayInvoker) (Object) d).auctionmod$setBillboardConstraints(Display.BillboardConstraints.CENTER);
        ((DisplayInvoker) (Object) d).auctionmod$setTransformation(new Transformation(
                new Vector3f(0f, 0.4f, 0f), new Quaternionf(), new Vector3f(0.7f, 0.7f, 0.7f), new Quaternionf()));
        level.addEntity(d);
        d.tick();
        parts.add(d);
    }
}
