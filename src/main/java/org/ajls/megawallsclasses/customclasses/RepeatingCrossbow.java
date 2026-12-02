package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.InitializeClass;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class RepeatingCrossbow extends AbstractCustomClass{
    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getClassItem(Material.DIAMOND_HELMET, false);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getClassItem(Material.IRON_CHESTPLATE, false);
        chestplate.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getClassItem(Material.GOLDEN_LEGGINGS, false);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getClassItem(Material.NETHERITE_BOOTS, false);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 2);
        boots.addEnchantment(Enchantment.FEATHER_FALLING, 4);
        return boots;

    }
}
