package com.rustguns.client;

import com.rustguns.RustGuns;
import com.rustguns.entity.ModEntities;
import com.rustguns.item.GunItem;
import com.rustguns.item.ModComponents;
import com.rustguns.net.ModNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class RustGunsClient implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(RustGuns.MODID, "main"));
    private static KeyBinding reloadKey, inspectKey;

    @Override
    public void onInitializeClient() {
        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rustguns.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
        inspectKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rustguns.inspect", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));

        EntityRendererRegistry.register(ModEntities.BULLET, BulletRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            boolean holdsGun = client.player.getMainHandStack().getItem() instanceof GunItem;
            while (reloadKey.wasPressed()) if (holdsGun) ClientPlayNetworking.send(new ModNetwork.ReloadPayload());
            while (inspectKey.wasPressed()) if (holdsGun) ClientPlayNetworking.send(new ModNetwork.InspectPayload());
        });

        // отдача: подбрасываем камеру
        ClientPlayNetworking.registerGlobalReceiver(ModNetwork.RecoilPayload.ID, (payload, ctx) -> {
            var p = ctx.player();
            p.setPitch(MathHelper.clamp(p.getPitch() - payload.pitch(), -90f, 90f));
            p.setYaw(p.getYaw() + payload.yaw());
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
            ItemStack s = mc.player.getMainHandStack();
            if (!(s.getItem() instanceof GunItem gun)) return;
            int ammo = s.getOrDefault(ModComponents.AMMO, 0);
            String reserve = mc.player.isCreative() ? "∞" : String.valueOf(gun.countAmmo(mc.player));
            String text = ammo + " / " + gun.type.magSize + "   [" + reserve + "]";
            int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
            ctx.drawTextWithShadow(mc.textRenderer, text, w - 20 - mc.textRenderer.getWidth(text), h - 40, ammo == 0 ? 0xFFFF5555 : 0xFFFFFFFF);
            if (GunItem.isReloading(s, mc.world.getTime())) {
                Text t = Text.translatable("hud.rustguns.reloading");
                ctx.drawTextWithShadow(mc.textRenderer, t, w - 20 - mc.textRenderer.getWidth(t), h - 52, 0xFFFFD455);
            }
        });
    }
}
