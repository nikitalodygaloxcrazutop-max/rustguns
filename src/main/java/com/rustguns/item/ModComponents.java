package com.rustguns.item;

import com.mojang.serialization.Codec;
import com.rustguns.RustGuns;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Состояние оружия хранится в компонентах предмета (в 1.21 вместо NBT) и синхронизируется с клиентом само. */
public class ModComponents {
    public static final ComponentType<Integer> AMMO = reg("ammo", ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build());
    public static final ComponentType<Long> NEXT_SHOT = reg("next_shot", ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());
    public static final ComponentType<Long> RELOAD_END = reg("reload_end", ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());
    public static final ComponentType<Long> INSPECT_END = reg("inspect_end", ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());
    public static final ComponentType<Float> HEAT = reg("heat", ComponentType.<Float>builder().codec(Codec.FLOAT).packetCodec(PacketCodecs.FLOAT).build());
    public static final ComponentType<Long> HEAT_TIME = reg("heat_time", ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());
    public static final ComponentType<Integer> BURST = reg("burst", ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build());
    public static final ComponentType<Long> BURST_TIME = reg("burst_time", ComponentType.<Long>builder().codec(Codec.LONG).packetCodec(PacketCodecs.VAR_LONG).build());

    private static <T> ComponentType<T> reg(String name, ComponentType<T> type) {
        return Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(RustGuns.MODID, name), type);
    }

    public static void init() {}
}
