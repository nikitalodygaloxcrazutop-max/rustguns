package com.rustguns.effect;

import com.rustguns.RustGuns;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class ModEffects {
    public static final RegistryEntry<StatusEffect> BLEEDING =
            Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(RustGuns.MODID, "bleeding"), new BleedingEffect());

    public static void init() {}
}
