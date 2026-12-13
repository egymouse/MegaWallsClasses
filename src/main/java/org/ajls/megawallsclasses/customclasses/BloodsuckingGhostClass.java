package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class BloodsuckingGhostClass extends AbstractCustomClass {
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.IRON_SWORD);
        return classSword;
    }


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_HELMET);
        helmet.addEnchantment(Enchantment.UNBREAKING, 3);
        ItemStackU.setLeatherArmorColor(helmet, Color.RED);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_CHESTPLATE);
        chestplate.addEnchantment(Enchantment.UNBREAKING, 3);
        ItemStackU.setLeatherArmorColor(chestplate, Color.RED);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_LEGGINGS);
        leggings.addEnchantment(Enchantment.UNBREAKING, 3);
        ItemStackU.setLeatherArmorColor(leggings, Color.RED);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_BOOTS);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 3);
        ItemStackU.setLeatherArmorColor(boots, Color.RED);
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
