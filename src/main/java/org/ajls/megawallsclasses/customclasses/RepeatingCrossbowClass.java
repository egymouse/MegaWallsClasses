package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class RepeatingCrossbowClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.NETHERITE_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassItemDefault(Material.LEATHER_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassItemDefault(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassItemDefault(Material.NETHERITE_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassItemDefault(Material.DIAMOND_BOOTS);
        return boots;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.CROSSBOW, 1);
        ItemStackU.setDisplayName(itemStack, "诸葛连弩");
        return itemStack;
    }
}
