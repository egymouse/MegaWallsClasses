package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class ImmobilizationGeneClass extends AbstractCustomClass{
    public static TimestampMap<UUID>  immobilizedPlayers_timestamp = new TimestampMap<>();

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.CHAINMAIL_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.GOLDEN_BOOTS);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 2);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.SWEET_BERRIES, 64);
    }


    @Override
    public void initializeClassItems() {
//        addClassItem(() -> {
//            ItemStack tippedArrow = new ItemStack(Material.ARROW, 64);
//            PotionMeta potionMeta = (PotionMeta) tippedArrow.getItemMeta();
//            potionMeta.setBasePotionType(PotionType.STRONG_HEALING);
//            tippedArrow.setItemMeta(potionMeta);
//            ItemStackU.setStringPersistentData(tippedArrow, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
//            return tippedArrow;
//        });
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.LADDER, 1);
        ItemStackU.setDisplayName(itemStack, "定身基因");
        return itemStack;
    }
}
