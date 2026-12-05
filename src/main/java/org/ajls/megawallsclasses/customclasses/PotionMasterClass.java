package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Iterator;

public class PotionMasterClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.DIAMOND_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = InitializeClass.getSuperpowerClassDefaultItem(Material.DIAMOND_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = InitializeClass.getSuperpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = InitializeClass.getSuperpowerClassDefaultItem(Material.GOLDEN_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = InitializeClass.getSuperpowerClassDefaultItem(Material.NETHERITE_BOOTS);
        boots.addEnchantment(Enchantment.SOUL_SPEED, 2);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_RABBIT, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.BREWING_STAND, 1);
        ItemStackU.setDisplayName(itemStack, "药魂巨匠");
        return itemStack;
    }


    public static void applyPotionEffect(Player player, boolean isBeneficial) {
        PotionEffectType.Category category = PotionEffectType.Category.BENEFICIAL;
        if (!isBeneficial) {
            category = PotionEffectType.Category.HARMFUL;
        }
        Iterator<PotionEffectType> iterator = Registry.POTION_EFFECT_TYPE.iterator();
        while (iterator.hasNext()) {
            PotionEffectType potionEffectType = iterator.next();
            if (potionEffectType.getEffectCategory() == category) {
                player.addPotionEffect(new PotionEffect(potionEffectType, 200, 2, true, true));
                break;
            }
        }
    }
}
