package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class HeartOfTheSeaClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack trident = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.TRIDENT);
        ItemStackU.setDisplayName(trident, "上冰三叉戟");
        trident.addEnchantment(Enchantment.LOYALTY, 2);
        trident.addEnchantment(Enchantment.IMPALING, 5);
        return trident;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.TURTLE_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.CHAINMAIL_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.DIAMOND_BOOTS);
        boots.addEnchantment(Enchantment.DEPTH_STRIDER, 3);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_CHICKEN, 64);
    }



    @Override
    public void initializeClassItems() {
        addClassItem(() -> {
            ItemStack trident = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.TRIDENT);
            ItemStackU.setDisplayName(trident, "下海三叉戟");
            trident.addEnchantment(Enchantment.RIPTIDE, 2);
            trident.addEnchantment(Enchantment.IMPALING, 5);
            return trident;
        }, 3);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.HEART_OF_THE_SEA, 1);
        ItemStackU.setDisplayName(itemStack, "海洋之心");
        return itemStack;
    }
}
