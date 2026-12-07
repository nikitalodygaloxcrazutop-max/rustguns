package com.rustguns.item;

import com.rustguns.WorldUtil;
import com.rustguns.entity.BulletEntity;
import com.rustguns.entity.ModEntities;
import com.rustguns.net.ModNetwork;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class GunItem extends Item {
    public static final int INSPECT_TICKS = 60;

    /** Авторский паттерн спрея АК (номер выстрела в очереди): вверх, затем влево, потом вправо. */
    private static final float[] AK_PITCH = {2.4f,2.3f,2.2f,2.1f,2.0f,1.9f,1.8f,1.7f,1.6f,1.5f,1.4f,1.3f,1.2f,1.2f,1.1f,1.1f,1.0f,1.0f,1.0f,0.9f,0.9f,0.9f,0.8f,0.8f,0.8f,0.8f,0.8f,0.8f,0.8f,0.8f};
    private static final float[] AK_YAW   = {0.0f,0.1f,-0.1f,0.2f,-0.4f,-0.6f,-0.8f,-0.9f,-1.0f,-0.9f,-0.8f,-0.6f,-0.3f,0.2f,0.6f,0.9f,1.1f,1.2f,1.1f,0.9f,0.5f,-0.2f,-0.7f,-1.0f,-0.9f,-0.3f,0.5f,1.0f,0.9f,0.2f};

    public final GunType type;

    public GunItem(GunType type, Item.Settings settings) {
        super(settings);
        this.type = type;
    }

    public ItemStack createLoaded() {
        ItemStack s = new ItemStack(this);
        s.set(ModComponents.AMMO, type.magSize);
        return s;
    }

    public static boolean isReloading(ItemStack s, long now) {
        long end = s.getOrDefault(ModComponents.RELOAD_END, 0L);
        return end > 0 && now < end;
    }

    // ---------- стрельба ----------

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        ItemStack stack = player.getStackInHand(hand);
        if (world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) tryShoot(sw, sp, stack);
        if (type.automatic) player.setCurrentHand(hand); // зажатая ПКМ = очередь
        return ActionResult.CONSUME;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (type.automatic && world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) tryShoot(sw, sp, stack);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) { return 72000; }

    public void tryShoot(ServerWorld world, ServerPlayerEntity p, ItemStack stack) {
        long now = world.getTime();
        if (isReloading(stack, now) || now < stack.getOrDefault(ModComponents.NEXT_SHOT, 0L)) return;

        int ammo = stack.getOrDefault(ModComponents.AMMO, 0);
        if (ammo <= 0) {
            stack.set(ModComponents.NEXT_SHOT, now + 10L);
            world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.PLAYERS, 0.8f, 1.6f);
            startReload(world, p, stack); // пустой магазин: автоперезарядка
            return;
        }
        stack.set(ModComponents.AMMO, ammo - 1);
        stack.set(ModComponents.NEXT_SHOT, now + type.fireDelay);
        stack.set(ModComponents.INSPECT_END, 0L);

        float spread = computeSpread(p, stack, now);
        Vec3d look = p.getRotationVec(1.0f);
        for (int i = 0; i < type.pellets; i++) {
            BulletEntity b = new BulletEntity(ModEntities.BULLET, world);
            b.setup(p, type);
            b.fire(look, spread);
            world.spawnEntity(b);
        }

        float pitch = type.pellets > 1 ? 0.6f : Math.max(0.7f, 1.8f - type.damage * 0.15f);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 3.0f, pitch);
        Vec3d muzzle = p.getEyePos().add(look);
        world.spawnParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.1, muzzle.z, 2, 0.03, 0.03, 0.03, 0.01);

        // отдача: у АК фиксированный паттерн (его можно выучить), у остального случайная
        float k = p.isSneaking() ? 0.7f : 1f;
        float rPitch, rYaw;
        if (type == GunType.AK47) {
            int n = (now - stack.getOrDefault(ModComponents.BURST_TIME, 0L) > 10) ? 0 : stack.getOrDefault(ModComponents.BURST, 0);
            int i = Math.min(n, AK_PITCH.length - 1);
            rPitch = AK_PITCH[i] * k;
            rYaw = AK_YAW[i] * k;
            stack.set(ModComponents.BURST, n + 1);
            stack.set(ModComponents.BURST_TIME, now);
        } else {
            rPitch = type.recoilPitch * k;
            rYaw = (p.getRandom().nextFloat() * 2f - 1f) * type.recoilYaw * k;
        }
        ServerPlayNetworking.send(p, new ModNetwork.RecoilPayload(rPitch, rYaw));
    }

    /** Разброс растёт с каждым выстрелом подряд, хуже в движении и в прыжке, лучше на присяде. */
    private float computeSpread(PlayerEntity p, ItemStack stack, long now) {
        float heat = Math.max(0f, stack.getOrDefault(ModComponents.HEAT, 0f) - (now - stack.getOrDefault(ModComponents.HEAT_TIME, 0L)) * 0.25f);
        float spread = Math.min(type.baseSpread + heat * type.spreadPerShot, type.maxSpread);
        if (!p.isOnGround()) spread *= 2.5f;
        else if (p.getVelocity().horizontalLengthSquared() > 0.003) spread *= 1.7f;
        if (p.isSneaking()) spread *= 0.6f;
        stack.set(ModComponents.HEAT, Math.min(heat + 1f, 30f));
        stack.set(ModComponents.HEAT_TIME, now);
        return spread;
    }

    // ---------- перезарядка / осмотр ----------

    public void startReload(ServerWorld world, ServerPlayerEntity p, ItemStack stack) {
        long now = world.getTime();
        if (isReloading(stack, now) || stack.getOrDefault(ModComponents.AMMO, 0) >= type.magSize) return;
        if (!p.isCreative() && countAmmo(p) == 0) {
            p.sendMessage(Text.translatable("msg.rustguns.no_ammo"), true);
            return;
        }
        stack.set(ModComponents.RELOAD_END, now + type.reloadTicks);
        stack.set(ModComponents.INSPECT_END, 0L);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE, SoundCategory.PLAYERS, 1f, 0.8f);
    }

    private void finishReload(ServerWorld world, ServerPlayerEntity p, ItemStack stack) {
        int have = stack.getOrDefault(ModComponents.AMMO, 0);
        int need = type.magSize - have;
        int taken = p.isCreative() ? need : removeAmmo(p, need);
        stack.set(ModComponents.AMMO, have + taken);
        stack.set(ModComponents.RELOAD_END, 0L);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_CROSSBOW_LOADING_END, SoundCategory.PLAYERS, 1f, 0.9f);
    }

    public void inspect(ServerWorld world, ServerPlayerEntity p, ItemStack stack) {
        long now = world.getTime();
        if (isReloading(stack, now) || now < stack.getOrDefault(ModComponents.INSPECT_END, 0L)) return;
        stack.set(ModComponents.INSPECT_END, now + INSPECT_TICKS);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.PLAYERS, 0.8f, 1.4f);
        p.sendMessage(Text.translatable("msg.rustguns.inspect", Text.translatable(getTranslationKey()),
                stack.getOrDefault(ModComponents.AMMO, 0), type.magSize), true);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof ServerPlayerEntity p)) return;
        long end = stack.getOrDefault(ModComponents.RELOAD_END, 0L);
        if (end <= 0) return;
        if (slot != EquipmentSlot.MAINHAND) { stack.set(ModComponents.RELOAD_END, 0L); return; } // сменил слот: перезарядка сорвана
        if (world.getTime() >= end) finishReload(world, p, stack);
    }

    public int countAmmo(PlayerEntity p) {
        Item ammo = ModItems.AMMO.get(type.ammo);
        Inventory inv = p.getInventory();
        int n = 0;
        for (int i = 0; i < inv.size(); i++) if (inv.getStack(i).isOf(ammo)) n += inv.getStack(i).getCount();
        return n;
    }

    private int removeAmmo(PlayerEntity p, int want) {
        Item ammo = ModItems.AMMO.get(type.ammo);
        Inventory inv = p.getInventory();
        int left = want;
        for (int i = 0; i < inv.size() && left > 0; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(ammo)) { int t = Math.min(left, s.getCount()); s.decrement(t); left -= t; }
        }
        return want - left;
    }

    // ---------- прочее ----------

    /** Чтобы смена компонентов (патроны) не вызывала анимацию "достал заново" после каждого выстрела. */
    public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) { return false; }

    public void appendTooltip(ItemStack stack, Item.TooltipContext context, TooltipDisplayComponent display, Consumer<Text> out, TooltipType tt) {
        String dmg = type.pellets > 1 ? type.pellets + " x " + type.damage : String.valueOf(type.damage);
        out.accept(Text.translatable("tooltip.rustguns.damage", dmg).formatted(Formatting.GRAY));
        out.accept(Text.translatable("tooltip.rustguns.pen", Math.round(type.armorPen * 100)).formatted(Formatting.GRAY));
        out.accept(Text.translatable("tooltip.rustguns.rpm", type.rpm()).formatted(Formatting.GRAY));
        out.accept(Text.translatable("tooltip.rustguns.range", type.rangeBlocks()).formatted(Formatting.GRAY));
        out.accept(Text.translatable("tooltip.rustguns.reload", String.format("%.1f", type.reloadTicks / 20f)).formatted(Formatting.GRAY));
        out.accept(Text.translatable("tooltip.rustguns.mag", type.magSize).formatted(Formatting.GRAY));
        out.accept(Text.translatable("item.rustguns." + type.ammo.id).formatted(Formatting.DARK_AQUA));
    }
}
