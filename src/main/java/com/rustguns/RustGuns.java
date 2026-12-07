package com.rustguns;

import com.rustguns.effect.ModEffects;
import com.rustguns.entity.ModEntities;
import com.rustguns.item.GunItem;
import com.rustguns.item.ModComponents;
import com.rustguns.item.ModItems;
import com.rustguns.item.ModTabs;
import com.rustguns.net.ModNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.util.ActionResult;

public class RustGuns implements ModInitializer {
    public static final String MODID = "rustguns";

    @Override
    public void onInitialize() {
        ModComponents.init();
        ModEffects.init();
        ModEntities.init();
        ModItems.init();
        ModTabs.init();
        ModNetwork.registerCommon();
        // с оружием в руках нельзя ломать блоки (даже в креативе)
        AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) ->
                player.getStackInHand(hand).getItem() instanceof GunItem ? ActionResult.FAIL : ActionResult.PASS);
    }
}
