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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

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
        // 1. 确定目标类别
        PotionEffectType.Category targetCategory = isBeneficial
                ? PotionEffectType.Category.BENEFICIAL
                : PotionEffectType.Category.HARMFUL;

        // 2. 收集所有符合类别的药水效果
        List<PotionEffectType> validEffects = new ArrayList<>();

        // 方式一：使用 Registry（较新版本）
        for (PotionEffectType type : Registry.POTION_EFFECT_TYPE) {
            if (type != null && type.getEffectCategory() == targetCategory) {
                validEffects.add(type);
            }
        }

        // 方式二：如果 Registry 不可用，回退到 values()（注意 values() 可能包含 null）
        // for (PotionEffectType type : PotionEffectType.values()) {
        //     if (type != null && type.getEffectCategory() == targetCategory) {
        //         validEffects.add(type);
        //     }
        // }

        // 3. 如果列表为空，直接返回（防止异常）
        if (validEffects.isEmpty()) {
            return;
        }

        // 4. 随机选择一个
        Random random = new Random();
        PotionEffectType chosenType = validEffects.get(random.nextInt(validEffects.size()));

        int duration = 200;
        if (chosenType.isInstant()) {
            duration = 1;
        }

        // 5. 应用效果
        player.addPotionEffect(new PotionEffect(chosenType, duration, 1, true, true));
    }
}
