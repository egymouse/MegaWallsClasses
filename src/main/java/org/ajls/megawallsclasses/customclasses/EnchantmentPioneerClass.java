package org.ajls.megawallsclasses.customclasses;

import io.papermc.paper.registry.RegistryAccess;
import net.md_5.bungee.api.ChatColor;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PotionU;
import org.ajls.lib.utils.RandomUtils;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.Random;

public class EnchantmentPioneerClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_BOOTS);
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
            PotionU.setBasePotionTye(potion, PotionType.LONG_FIRE_RESISTANCE);
            return potion;
        });
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.PURPLE_GLAZED_TERRACOTTA, 1);
        ItemStackU.setDisplayName(itemStack, ChatColor.DARK_PURPLE + "附魔先锋");
        return itemStack;
    }


    public static ItemStack[] getArmorAndMainhand(Player player) {
        ItemStack[] armorAndMainhand = new ItemStack[5];
        armorAndMainhand[0] = player.getInventory().getHelmet();
        armorAndMainhand[1] = player.getInventory().getChestplate();
        armorAndMainhand[2] = player.getInventory().getLeggings();
        armorAndMainhand[3] = player.getInventory().getBoots();
        armorAndMainhand[4] = player.getInventory().getItemInMainHand();
        return armorAndMainhand;
    }
    public static void upgrade(Player player) {

        Enchantment[] allEnchants = Enchantment.values();
        ItemStack[] armorAndMainhand = getArmorAndMainhand(player);
        Random random = RandomUtils.getRandom();
        ItemStack itemStack = armorAndMainhand[random.nextInt(armorAndMainhand.length)];

        ArrayList<Enchantment> validEnchantments = new ArrayList<>();
        for (Enchantment enchantment : allEnchants) {
            if (enchantment.canEnchantItem(itemStack) && !enchantment.isCursed()) {
                validEnchantments.add(enchantment);
            }
        }
        if (validEnchantments.isEmpty()) {
            Bukkit.broadcastMessage(itemStack.getType().name() + "找不到何时的附魔");
        }
        Enchantment chosen = validEnchantments.get(random.nextInt(validEnchantments.size()));

        int oldLevel = itemStack.getEnchantments().getOrDefault(chosen, 0);
        int newLevel = oldLevel + 1;
        if (newLevel > 255) {
            newLevel = 255;
            Bukkit.broadcastMessage("你怎么做到升到255级的");
        }
        itemStack.addUnsafeEnchantment(chosen, newLevel);

    }
}
