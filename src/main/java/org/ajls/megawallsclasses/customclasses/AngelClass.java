package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class AngelClass extends AbstractCustomClass{


    TimestampMap<UUID> divineInterventionReady = new TimestampMap<>();
    TimestampMap<UUID> divineInterventionActivated = new TimestampMap<>();
    TimestampMap<UUID> divineInterventionCooldown = new TimestampMap<>();


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classItem(Material.GOLDEN_HELMET);
        helmet.addEnchantment(Enchantment.PROTECTION, 2);
        return helmet;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.DIAMOND_LEGGINGS);
        leggings.addEnchantment(Enchantment.PROTECTION, 2);
        leggings.addEnchantment(Enchantment.PROJECTILE_PROTECTION, 2);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.BLUE);
        return boots;

    }


    public static int getDivineInterventionCooldownOffset() {
        return 120*20;
    }
}
