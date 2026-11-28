package com.example.freecam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class FreecamMod implements ClientModInitializer {
    public static boolean active = false;

    private static KeyBinding toggleKey;
    private static OtherClientPlayerEntity cam;
    private static float savedYaw, savedPitch;
    private static final double SPEED = 0.6;       // blocks per tick
    private static final double SPRINT_MULT = 3.0; // hold sprint to go faster

    @Override
    public void onInitializeClient() {
                KeyBinding.Category category = KeyBinding.Category.create(
                Identifier.of("freecam_underground", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.freecam.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                if (active) disable(client); else enable(client);
            }
            if (active) tickCamera(client);
        });
    }

    private static void enable(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        cam = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        cam.copyPositionAndRotation(mc.player);
        cam.noClip = true;
        savedYaw = mc.player.getYaw();
        savedPitch = mc.player.getPitch();
        mc.chunkCullingEnabled = false; // otherwise rock around you hides everything
        mc.setCameraEntity(cam);
        active = true;
        mc.player.sendMessage(Text.literal("Freecam ON (G to exit)"), true);
    }

    private static void disable(MinecraftClient mc) {
        active = false;
        mc.chunkCullingEnabled = true;
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
            mc.player.setYaw(savedYaw);
            mc.player.setPitch(savedPitch);
            mc.player.sendMessage(Text.literal("Freecam OFF"), true);
        }
        cam = null;
    }

    private static void tickCamera(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || cam == null) {
            if (active) { active = false; mc.chunkCullingEnabled = true; }
            return;
        }
        // Mouse look rotates the real player; mirror it to the camera.
        cam.prevYaw = cam.getYaw();
        cam.prevPitch = cam.getPitch();
        cam.setYaw(mc.player.getYaw());
        cam.setPitch(mc.player.getPitch());
        cam.prevHeadYaw = cam.headYaw;
        cam.headYaw = cam.getYaw();

        if (mc.currentScreen != null) return;

        Vec3d fwd = cam.getRotationVec(1.0f);
        double yawRad = Math.toRadians(cam.getYaw());
        Vec3d right = new Vec3d(-Math.cos(yawRad), 0, -Math.sin(yawRad));

        Vec3d move = Vec3d.ZERO;
        if (mc.options.forwardKey.isPressed()) move = move.add(fwd);
        if (mc.options.backKey.isPressed())    move = move.subtract(fwd);
        if (mc.options.rightKey.isPressed())   move = move.add(right);
        if (mc.options.leftKey.isPressed())    move = move.subtract(right);
        if (mc.options.jumpKey.isPressed())    move = move.add(0, 1, 0);
        if (mc.options.sneakKey.isPressed())   move = move.add(0, -1, 0);

        double speed = SPEED * (mc.options.sprintKey.isPressed() ? SPRINT_MULT : 1.0);
        if (move.lengthSquared() > 0) move = move.normalize().multiply(speed);

        Entity e = cam;
        e.prevX = e.lastRenderX = e.getX();
        e.prevY = e.lastRenderY = e.getY();
        e.prevZ = e.lastRenderZ = e.getZ();
        e.setPosition(e.getX() + move.x, e.getY() + move.y, e.getZ() + move.z);
    }
}
