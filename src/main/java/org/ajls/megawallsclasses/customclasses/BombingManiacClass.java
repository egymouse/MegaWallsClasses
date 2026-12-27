package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.UUID;

public class BombingManiacClass extends AbstractCustomClass{
    public static HashSet<UUID> explosiveSnowball = new HashSet<>();
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.superpowerClassNonDroppableItem(Material.DIAMOND_SWORD);
        return classSword;
    }

    @Override
    public ItemStack createClassBow() {
        ItemStack classBow = ClassItemFactory.superpowerClassDefaultItem(Material.CROSSBOW);
        return classBow;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.CREEPER_HEAD);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        chestplate.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_LEGGINGS);
        leggings.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_BOOTS);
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

    public static ItemStack explosiveSnowball(int amount) {
        ItemStack snowball = new ItemStack(Material.SNOWBALL, amount);
        ItemStackU.setStringPersistentData(snowball, NameSpacedKeys.EXPLOSIVE_SNOWBALL, "explosiveSnowball");
        return snowball;
    }

    public static boolean isExplosiveSnowball(ItemStack itemStack) {
        return ItemStackU.hasStringPersistentData(itemStack, NameSpacedKeys.EXPLOSIVE_SNOWBALL);
    }
}
