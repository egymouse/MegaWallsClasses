package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

public class LunarReach extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        ItemStackU.setAttributePlayerBlockRange(classSword, 10);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_HELMET);
        ItemStackU.setLeatherArmorColor(helmet, Color.ORANGE);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_CHESTPLATE);
        ItemStackU.setLeatherArmorColor(chestplate, Color.ORANGE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.ORANGE);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.ORANGE);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.PUMPKIN_PIE, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.END_STONE, 1);
        ItemStackU.setDisplayName(itemStack, "九天揽月");
        return itemStack;
    }
}
