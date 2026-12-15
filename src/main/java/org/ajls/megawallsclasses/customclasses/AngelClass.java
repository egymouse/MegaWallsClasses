package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.advanced.HaxhMap;
import org.ajls.lib.advanced.hashMap.HaxhMapTimes;
import org.ajls.lib.collections.HashBiSetMultimap;
import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class AngelClass extends AbstractCustomClass{


//    public static TimestampMap<UUID> divineInterventionReady = new TimestampMap<>();
    public static TimestampMap<UUID> divineInterventionActivated = new TimestampMap<>();
    public static TimestampMap<UUID> divineInterventionCooldown = new TimestampMap<>();
    //todo lib加一个victim, damager, times的map（map嵌套map)


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classItem(Material.GOLDEN_HELMET);
        helmet.addEnchantment(Enchantment.PROTECTION, 2);
        return helmet;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.classItem(Material.DIAMOND_LEGGINGS);
        leggings.addEnchantment(Enchantment.PROTECTION, 2);
        leggings.addEnchantment(Enchantment.PROJECTILE_PROTECTION, 2);
        return leggings;
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.LIGHT_WEIGHTED_PRESSURE_PLATE, 1);
        ItemStackU.setDisplayName(itemStack, "天使");
        return itemStack;
    }


    public static int getDivineInterventionCooldownOffset() {
        return 120*20;
    }


    public static void addDiscipline(Player angel, Player enemy) {

    }
}
