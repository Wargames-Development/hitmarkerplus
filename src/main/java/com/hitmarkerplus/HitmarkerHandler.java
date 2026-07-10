package com.hitmarkerplus;

import com.flansmod.common.guns.EntityBullet;
import com.flansmod.common.guns.EntityDamageSourceFlans;
import com.hitmarkerplus.network.PacketHitmarker;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class HitmarkerHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        // Server only
        if (event.entity == null || event.entity.worldObj == null) return;
        if (event.entity.worldObj.isRemote) return;

        if (event.source == null) return;

        HitResult hitResult = getHitResult(event.source);
        if (hitResult == null) return;

        // Send packet to shooter only
        HitmarkerPlus.NET.sendTo(new PacketHitmarker(hitResult.headshot), hitResult.shooter);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        // Server only
        if (event.entity == null || event.entity.worldObj == null) return;
        if (event.entity.worldObj.isRemote) return;

        if (event.source == null) return;

        HitResult hitResult = getHitResult(event.source);
        if (hitResult == null) return;

        double distance = hitResult.shooter.getDistanceToEntity(event.entity);
        if (distance <= 50.0D) return;

        HitmarkerPlus.NET.sendTo(PacketHitmarker.killDistance((int) Math.round(distance)), hitResult.shooter);
    }

    private HitResult getHitResult(DamageSource source) {
        if (source instanceof EntityDamageSourceFlans) {
            EntityDamageSourceFlans flansSource = (EntityDamageSourceFlans) source;
            if (flansSource.shooter instanceof EntityPlayerMP) {
                return new HitResult((EntityPlayerMP) flansSource.shooter, flansSource.headshot);
            }
        }

        Entity src = source.getSourceOfDamage();
        if (src instanceof EntityBullet) {
            EntityBullet bullet = (EntityBullet) src;
            if (bullet.owner instanceof EntityPlayerMP) {
                return new HitResult((EntityPlayerMP) bullet.owner, bullet.lastHitHeadshot);
            }
        }

        return null;
    }

    private static final class HitResult {
        private final EntityPlayerMP shooter;
        private final boolean headshot;

        private HitResult(EntityPlayerMP shooter, boolean headshot) {
            this.shooter = shooter;
            this.headshot = headshot;
        }
    }
}
