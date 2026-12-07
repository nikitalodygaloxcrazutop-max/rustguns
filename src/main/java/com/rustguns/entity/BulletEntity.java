package com.rustguns.entity;

import com.rustguns.WorldUtil;
import com.rustguns.effect.ModEffects;
import com.rustguns.item.GunType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Пуля. Летит только на сервере (клиенты получают позицию от трекера), с гравитацией,
 * падением урона на дистанции, хэдшотом и частичным игнорированием брони.
 */
public class BulletEntity extends ProjectileEntity {
    private GunType gun = GunType.AK47;
    private int life;

    public BulletEntity(EntityType<? extends BulletEntity> type, World world) { super(type, world); }

    @Override protected void initDataTracker(DataTracker.Builder builder) {}

    public void setup(PlayerEntity owner, GunType g) {
        setOwner(owner);
        gun = g;
        setPosition(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    public void fire(Vec3d dir, float spreadDegrees) {
        setVelocity(dir.x, dir.y, dir.z, gun.speed, spreadDegrees);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(WorldUtil.of(this) instanceof ServerWorld sw)) return;
        Vec3d m = getVelocity();
        HitResult hit = ProjectileUtil.getCollision(this, this::canHit);
        if (hit.getType() != HitResult.Type.MISS) {
            onCollision(hit);
            if (isRemoved()) return;
        }
        setPosition(getX() + m.x, getY() + m.y, getZ() + m.z);
        setVelocity(m.x, m.y - gun.gravity, m.z);
        sw.spawnParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 1, 0, 0, 0, 0); // трассер
        if (++life > gun.rangeTicks) discard();
    }

    @Override
    protected void onEntityHit(EntityHitResult r) {
        if (!(WorldUtil.of(this) instanceof ServerWorld sw)) return;
        Entity target = r.getEntity();
        Entity owner = getOwner();

        float falloff = gun.pellets > 1 ? 0.85f : 0.4f;
        float dmg = gun.damage * (1f - falloff * (life / (float) gun.rangeTicks));
        boolean head = target instanceof LivingEntity le && r.getPos().y >= le.getEyeY() - 0.2;
        if (head) dmg *= 2.0f;

        float piercing = dmg * gun.armorPen; // эта часть идёт мимо брони
        float normal = dmg - piercing;       // эта часть режется бронёй
        hurt(sw, target, sw.getDamageSources().thrown(this, owner), normal);
        hurt(sw, target, sw.getDamageSources().indirectMagic(this, owner), piercing);

        if (target instanceof LivingEntity le) {
            le.timeUntilRegen = 0; // чтобы следующая пуля/дробинка тоже прошла
            if (random.nextFloat() < gun.bleedChance)
                le.addStatusEffect(new StatusEffectInstance(ModEffects.BLEEDING, 200, 0));
        }
        if (owner instanceof ServerPlayerEntity sp)
            sp.playSoundToPlayer(SoundEvents.ENTITY_ARROW_HIT_PLAYER, SoundCategory.PLAYERS, 0.6f, head ? 1.7f : 1.2f);
        discard();
    }

    private void hurt(ServerWorld sw, Entity t, DamageSource src, float amount) {
        if (amount <= 0f) return;
        if (t instanceof LivingEntity le) le.timeUntilRegen = 0;
        t.damage(sw, src, amount);
    }

    @Override
    protected void onBlockHit(BlockHitResult r) {
        if (WorldUtil.of(this) instanceof ServerWorld sw) {
            Vec3d p = r.getPos();
            BlockState state = sw.getBlockState(r.getBlockPos());
            sw.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, state), p.x, p.y, p.z, 6, 0.05, 0.05, 0.05, 0.05);
        }
        discard();
    }
}
