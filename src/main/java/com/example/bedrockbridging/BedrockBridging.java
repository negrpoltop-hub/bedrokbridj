package com.example.bedrockbridging;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BedrockBridging implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient()) return ActionResult.PASS;

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.interactionManager == null || mc.crosshairTarget == null) return ActionResult.PASS;
            if (mc.crosshairTarget.getType() != HitResult.Type.MISS) return ActionResult.PASS;
            if (!(player.getStackInHand(hand).getItem() instanceof BlockItem)) return ActionResult.PASS;
            if (!player.isSneaking() || player.getPitch() < 45f) return ActionResult.PASS;

            BlockPos support = BlockPos.ofFloored(player.getX(), player.getY() - 1.0E-3 - 1, player.getZ());
            BlockState supportState = world.getBlockState(support);
            if (!supportState.isSolidBlock(world, support)) return ActionResult.PASS;

            Direction face = Direction.fromRotation(player.getYaw()).getOpposite();
            BlockPos target = support.offset(face);
            if (!world.getBlockState(target).isReplaceable()) return ActionResult.PASS;

            Vec3d hitPos = Vec3d.ofCenter(support).offset(face, 0.5);
            BlockHitResult hit = new BlockHitResult(hitPos, face, support, false);

            ActionResult result = mc.interactionManager.interactBlock(mc.player, hand, hit);
            if (result.isAccepted()) {
                player.swingHand(hand);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
