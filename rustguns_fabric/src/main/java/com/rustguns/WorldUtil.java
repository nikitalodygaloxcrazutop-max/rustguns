package com.rustguns;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/** Единственное место, где берём мир сущности. Если в вашем маппинге метод называется иначе (getWorld), правьте только здесь. */
public final class WorldUtil {
    private WorldUtil() {}
    public static World of(Entity e) { return e.getEntityWorld(); }
}
