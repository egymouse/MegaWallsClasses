package org.ajls.megawallsclasses.utils;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;

public class EventU {
    public static double getFinalHealth(EntityDamageEvent event) {
        return org.ajls.lib.utils.EventU.getFinalHealth(event);
    }

    public static double getFinalDamage(EntityDamageEvent event) {
        return org.ajls.lib.utils.EventU.getFinalDamage(event);
    }
}
