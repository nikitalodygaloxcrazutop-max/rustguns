package com.rustguns.item;

import com.rustguns.RustGuns;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ModItems {
    public static final Map<GunType, Item> GUNS = new EnumMap<>(GunType.class);
    public static final Map<AmmoType, Item> AMMO = new EnumMap<>(AmmoType.class);

    private static Item register(String id, int maxCount, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(RustGuns.MODID, id));
        Item.Settings settings = new Item.Settings().registryKey(key).maxCount(maxCount);
        return Registry.register(Registries.ITEM, key, factory.apply(settings));
    }

    public static void init() {
        // Нет рецептов, нет лута, нет редкости: только креатив.
        for (GunType t : GunType.values()) GUNS.put(t, register(t.id, 1, s -> new GunItem(t, s)));
        for (AmmoType a : AmmoType.values()) AMMO.put(a, register(a.id, 64, Item::new));
    }
}
