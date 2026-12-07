package com.rustguns.item;

import com.rustguns.RustGuns;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModTabs {
    public static void init() {
        Registry.register(Registries.ITEM_GROUP, Identifier.of(RustGuns.MODID, "main"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.rustguns"))
                        .icon(() -> new ItemStack(ModItems.GUNS.get(GunType.AK47)))
                        .entries((ctx, entries) -> {
                            for (GunType t : GunType.values()) entries.add(((GunItem) ModItems.GUNS.get(t)).createLoaded());
                            for (AmmoType a : AmmoType.values()) entries.add(new ItemStack(ModItems.AMMO.get(a)));
                        })
                        .build());
    }
}
