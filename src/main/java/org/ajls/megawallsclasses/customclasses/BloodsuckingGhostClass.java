package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class BloodsuckingGhostClass extends AbstractCustomClass {
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_HELMET);
        helmet.addEnchantment(Enchantment.UNBREAKING, 3);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_CHESTPLATE);
        chestplate.addEnchantment(Enchantment.UNBREAKING, 3);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_LEGGINGS);
        leggings.addEnchantment(Enchantment.UNBREAKING, 3);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.LEATHER_BOOTS);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 3);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.SPIDER_EYE, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.REDSTONE, 1);
        ItemStackU.setDisplayName(itemStack, "吸血之鬼");
        return itemStack;
    }
}
