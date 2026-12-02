package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.UUID;

public class BombingManiac extends AbstractCustomClass{
    public static HashSet<UUID> explosiveSnowball = new HashSet<>();
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = new ItemStack(Material.DIAMOND_SWORD);
        return classSword;
    }

    @Override
    public ItemStack createClassBow() {
        ItemStack classBow = new ItemStack(Material.CROSSBOW);
        return classBow;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.CREEPER_HEAD);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        chestplate.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_LEGGINGS);
        leggings.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_BOOTS);
        boots.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.PUMPKIN_PIE, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.END_CRYSTAL, 1);
        ItemStackU.setDisplayName(itemStack, "爆炸狂魔");
        return itemStack;
    }
}
