package com.rustguns.item;

/** Три типа патронов, как в Rust. */
public enum AmmoType {
    RIFLE("rifle_ammo"),      // винтовочные: АК
    PISTOL("pistol_ammo"),    // пистолетные: MP5, Томпсон, Револьвер, Питон
    SHOTGUN("shotgun_ammo");  // дробь: двустволка

    public final String id;
    AmmoType(String id) { this.id = id; }
}
