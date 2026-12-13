package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class KnockbackSupermanClass extends AbstractCustomClass {
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.NETHERITE_SWORD);
        classSword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 45);
        return classSword;
    }


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.DIAMOND_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.NETHERITE_BOOTS);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 2);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_SALMON, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.NETHERITE_SWORD, 1);
        ItemStackU.setDisplayName(itemStack, "击退超人");
        return itemStack;
    }
}
