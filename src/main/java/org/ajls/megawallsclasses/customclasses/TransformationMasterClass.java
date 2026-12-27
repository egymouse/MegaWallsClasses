package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PotionU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;

public class TransformationMasterClass extends AbstractCustomClass {

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_BOOTS);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_MUTTON, 64);
    }


    @Override
    public void initializeClassItems() {
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.STRONG_HEALING);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.LINGERING_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_FIRE_RESISTANCE);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.SPLASH_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_LEAPING);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.LINGERING_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_WEAKNESS);
            return potion;
        });

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE, 1);
        ItemStackU.setDisplayName(itemStack, ChatColor.WHITE + "幻变大师");
        return itemStack;
    }
}
