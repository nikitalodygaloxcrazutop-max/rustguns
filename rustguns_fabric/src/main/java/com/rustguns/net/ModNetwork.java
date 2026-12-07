package com.rustguns.net;

import com.rustguns.RustGuns;
import com.rustguns.WorldUtil;
import com.rustguns.item.GunItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public class ModNetwork {
    public record ReloadPayload() implements CustomPayload {
        public static final CustomPayload.Id<ReloadPayload> ID = new CustomPayload.Id<>(Identifier.of(RustGuns.MODID, "reload"));
        public static final PacketCodec<RegistryByteBuf, ReloadPayload> CODEC = PacketCodec.unit(new ReloadPayload());
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record InspectPayload() implements CustomPayload {
        public static final CustomPayload.Id<InspectPayload> ID = new CustomPayload.Id<>(Identifier.of(RustGuns.MODID, "inspect"));
        public static final PacketCodec<RegistryByteBuf, InspectPayload> CODEC = PacketCodec.unit(new InspectPayload());
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record RecoilPayload(float pitch, float yaw) implements CustomPayload {
        public static final CustomPayload.Id<RecoilPayload> ID = new CustomPayload.Id<>(Identifier.of(RustGuns.MODID, "recoil"));
        public static final PacketCodec<RegistryByteBuf, RecoilPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.FLOAT, RecoilPayload::pitch, PacketCodecs.FLOAT, RecoilPayload::yaw, RecoilPayload::new);
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerCommon() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S().register(ReloadPayload.ID, ReloadPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S().register(InspectPayload.ID, InspectPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(RecoilPayload.ID, RecoilPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ReloadPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity p = ctx.player();
            ItemStack s = p.getMainHandStack();
            if (s.getItem() instanceof GunItem g) g.startReload((ServerWorld) WorldUtil.of(p), p, s);
        });
        ServerPlayNetworking.registerGlobalReceiver(InspectPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity p = ctx.player();
            ItemStack s = p.getMainHandStack();
            if (s.getItem() instanceof GunItem g) g.inspect((ServerWorld) WorldUtil.of(p), p, s);
        });
    }
}
