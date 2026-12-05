package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class ImmortalRedemptionClass extends AbstractCustomClass{

    public static int TOTEM_REFRESH_CD = 100;  //original 20
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        classSword.addEnchantment(Enchantment.SHARPNESS, 2);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.DIAMOND_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.DIAMOND_BOOTS);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_CHICKEN, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.TOTEM_OF_UNDYING, 1);
        ItemStackU.setDisplayName(itemStack, "不死救赎");
        return itemStack;
    }
}
