package pl.autolever;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class AutoLever implements ClientModInitializer {
    static boolean auto = false, feetOn = true, headOn = true, hud = true;
    static int delay = 4;
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping once = key("key.autolever.once", GLFW.GLFW_KEY_R);
        KeyMapping toggle = key("key.autolever.toggle", GLFW.GLFW_KEY_G);
        KeyMapping menu = key("key.autolever.menu", GLFW.GLFW_KEY_K);

        HudRenderCallback.EVENT.register((g, tick) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!auto || !hud || mc.options.hideGui) return;
            g.fillGradient(4, 4, 104, 18, 0xE07B2FF7, 0xE0F107A3);
            g.drawString(mc.font, "● Auto dźwignie", 10, 7, 0xFFFFFFFF);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.level == null) {
                auto = false;
                return;
            }
            while (toggle.consumeClick()) {
                auto = !auto;
                mc.player.displayClientMessage(
                        Component.literal("Auto dźwignie: " + (auto ? "WŁ." : "WYŁ.")), true);
            }
            while (menu.consumeClick()) mc.setScreen(new LeverScreen());
            boolean now = false;
            while (once.consumeClick()) now = true;

            if (cooldown > 0) cooldown--;
            if (mc.screen != null) return;

            if (now || (auto && cooldown == 0)) {
                place(mc);
                cooldown = delay; // 20 tickow = 1 s
            }
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, "category.autolever"));
    }

    /** Stawia dzwignie z drugiej reki na poziomie nog i glowy, na sasiedniej scianie. */
    private void place(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player.isSpectator()) return;
        BlockPos feet = player.blockPosition();

        for (BlockPos target : new BlockPos[]{feet, feet.above()}) {
            if (target.equals(feet) ? !feetOn : !headOn) continue;
            if (!player.getOffhandItem().is(Items.LEVER)) return;
            if (!mc.level.getBlockState(target).canBeReplaced()) continue;

            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos wall = target.relative(dir);
                Direction side = dir.getOpposite();
                if (!mc.level.getBlockState(wall).isFaceSturdy(mc.level, wall, side)) continue;

                Vec3 hit = Vec3.atCenterOf(wall).add(side.getStepX() * 0.5, 0, side.getStepZ() * 0.5);
                BlockHitResult result = new BlockHitResult(hit, side, wall, false);
                if (mc.gameMode.useItemOn(player, InteractionHand.OFF_HAND, result).consumesAction()) {
                    player.swing(InteractionHand.OFF_HAND);
                    break;
                }
            }
        }
    }
}
