package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.collections.HashBiSetMultimap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class WitherKnight extends AbstractCustomClass{

    public static int MAX_WITHER_TOUCH = 7;
    public static HashMapInteger<UUID> wither_touch = new HashMapInteger<>(MAX_WITHER_TOUCH, 0, 0);
    public static HashBiSetMultimap<UUID, UUID> witherKnight_witherTouchVictim = new HashBiSetMultimap<>();
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getClassItem(Material.DIAMOND_CHESTPLATE);
        return chestplate;
    }


    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.MUSIC_DISC_11, 1);
        ItemStackU.setDisplayName(itemStack, "凋灵骑士");
        return itemStack;
    }
}
