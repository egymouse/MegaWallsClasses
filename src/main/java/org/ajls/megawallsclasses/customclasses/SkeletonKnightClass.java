package org.ajls.megawallsclasses.customclasses;

import net.md_5.bungee.api.ChatColor;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PotionU;
import org.ajls.lib.utils.RandomUtils;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.Random;

public class SkeletonKnightClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.NETHERITE_SWORD);  //其实没有特殊效果，只是有消失诅咒而已，可以加一个幻变拿它给骷髅马
        classSword.addEnchantment(Enchantment.SHARPNESS, 5);
        return classSword;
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
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.NETHERITE_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.DIAMOND_BOOTS);
        boots.addEnchantment(Enchantment.FEATHER_FALLING, 4);
        return boots;

    }

    @Override
    public ItemStack createClassOffhand() {
        ItemStack offhand = ClassItemFactory.superpowerClassDefaultItem(Material.SHIELD);
        return offhand;
    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_BEEF, 64);
    }


    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.DEAD_BRAIN_CORAL_BLOCK, 1);
        ItemStackU.setDisplayName(itemStack, ChatColor.WHITE + "骷髅骑士");
        return itemStack;
    }

    //todo 加入骷髅马
    //effect @e[tag=live] instant_damage 1 99
    //effect @e[tag=live] speed 2 3
    //effect @e[tag=live] jump_boost 2 3
    //kill @e[type=skeleton_horse,tag=!live]
    //tag @e remove live
    //execute @a[tag=ran4] ~~~ tag @e[r=15,type=minecraft:skeleton_horse] add livetag @e remove livetag @e remove live


}
