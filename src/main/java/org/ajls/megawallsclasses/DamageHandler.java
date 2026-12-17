package org.ajls.megawallsclasses;

import org.bukkit.Location;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class DamageHandler {

    public static void applyKnockback(LivingEntity victim, Entity damager, Entity causer, Location location) {
        DamageSource source = DamageSource.builder(DamageType.GENERIC) // 或 PLAYER_ATTACK
                .withCausingEntity(damager)     // 最终负责的实体（射手）
                .withDirectEntity(causer)        // 直接造成伤害的实体（箭矢）
                .withDamageLocation(location) // 伤害发生的位置
                .build();
        victim.damage(MyListener.KNOCKBACK_DAMAGE, source);
    }

    public static void applyKnockback(LivingEntity victim, Entity damager, Entity causer) {
        applyKnockback(victim, damager, causer, victim.getLocation());
    }

    public static void applyKnockback(LivingEntity victim, Entity damager) {
        applyKnockback(victim, damager, damager);

    }
}
