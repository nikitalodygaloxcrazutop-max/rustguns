package com.rustguns.item;

import static com.rustguns.item.AmmoType.*;

/**
 * Все характеристики оружия в одном месте. Урон указан в HP Minecraft (20 HP = 10 сердец),
 * разброс в градусах, скорость в блоках/тик.
 */
public enum GunType {
    //          id             ammo     dmg   pen    delay mag reload pellets base  perShot max  recP  recY  speed range grav    auto   bleed
    AK47(       "ak47",        RIFLE,   5.0f, 0.30f, 3,    30, 50,    1,      0.5f, 0.30f,  5.0f, 1.8f, 0.8f, 5.0f, 30,   0.010f, true,  0.10f),
    MP5(        "mp5",         PISTOL,  3.5f, 0.15f, 2,    30, 45,    1,      0.6f, 0.25f,  4.0f, 1.1f, 0.6f, 4.0f, 20,   0.015f, true,  0.08f),
    THOMPSON(   "thompson",    PISTOL,  4.0f, 0.20f, 3,    20, 55,    1,      0.6f, 0.28f,  4.5f, 1.4f, 0.7f, 4.0f, 22,   0.015f, true,  0.10f),
    REVOLVER(   "revolver",    PISTOL,  3.5f, 0.15f, 5,    8,  70,    1,      0.3f, 0.80f,  3.0f, 2.2f, 0.5f, 4.5f, 20,   0.015f, false, 0.10f),
    PYTHON(     "python",      PISTOL,  5.5f, 0.35f, 7,    6,  80,    1,      0.3f, 1.00f,  3.5f, 3.0f, 0.7f, 5.0f, 24,   0.012f, false, 0.20f),
    DOUBLE_BARREL("double_barrel", SHOTGUN, 1.8f, 0.10f, 8, 2,  60,    8,      3.5f, 0.00f,  8.0f, 4.5f, 0.4f, 3.5f, 8,    0.030f, false, 0.04f);

    public final String id;
    public final AmmoType ammo;
    public final float damage;        // урон одной пули/дробинки
    public final float armorPen;      // доля урона, игнорирующая броню (0..1)
    public final int fireDelay;       // тиков между выстрелами
    public final int magSize;
    public final int reloadTicks;
    public final int pellets;         // пуль за выстрел
    public final float baseSpread;    // базовый разброс, °
    public final float spreadPerShot; // прибавка разброса за каждый выстрел подряд, °
    public final float maxSpread;
    public final float recoilPitch;   // отдача вверх, °
    public final float recoilYaw;     // отдача в стороны (случайно ±), °
    public final float speed;
    public final int rangeTicks;      // время жизни пули
    public final float gravity;
    public final boolean automatic;
    public final float bleedChance;

    GunType(String id, AmmoType ammo, float damage, float armorPen, int fireDelay, int magSize, int reloadTicks,
            int pellets, float baseSpread, float spreadPerShot, float maxSpread, float recoilPitch, float recoilYaw,
            float speed, int rangeTicks, float gravity, boolean automatic, float bleedChance) {
        this.id = id; this.ammo = ammo; this.damage = damage; this.armorPen = armorPen;
        this.fireDelay = fireDelay; this.magSize = magSize; this.reloadTicks = reloadTicks; this.pellets = pellets;
        this.baseSpread = baseSpread; this.spreadPerShot = spreadPerShot; this.maxSpread = maxSpread;
        this.recoilPitch = recoilPitch; this.recoilYaw = recoilYaw; this.speed = speed;
        this.rangeTicks = rangeTicks; this.gravity = gravity; this.automatic = automatic; this.bleedChance = bleedChance;
    }

    public int rpm() { return 1200 / fireDelay; }
    public int rangeBlocks() { return Math.round(speed * rangeTicks); }
}
