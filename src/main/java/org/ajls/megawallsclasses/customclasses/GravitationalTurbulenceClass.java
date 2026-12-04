package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.UUID;

public class GravitationalTurbulenceClass extends AbstractCustomClass {
    public static HashSet<UUID> holeTridents = new HashSet<>();


    @Override
    public ItemStack createClassSword() {
        ItemStack trident = ClassItemFactory.classSword(Material.TRIDENT);
        trident.addEnchantment(Enchantment.LOYALTY, 2);
        return trident;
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
        ItemStack itemStack = new ItemStack(Material.BARRIER, 1);
        ItemStackU.setDisplayName(itemStack, "WIP,选的人是扎啤");
        return itemStack;
    }

    @Override
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Trident trident = (Trident) event.getEntity();
        UUID tridentUUID = trident.getUniqueId();
        Player player = (Player) trident.getShooter();
        UUID playerUUID = player.getUniqueId();
        ItemStack tridentItemStack = trident.getItemStack();

        tridentItemStack.setType(Material.BRICK);

//        // 原代码：占位符物品
//        ItemStack placeholderItem = new ItemStack(Material.BRICK);
//        ItemStackModify.setClassItem(placeholderItem);
//        ItemStackU.setStringPersistentData(placeholderItem, NameSpacedKeys.ITEM_TYPE, "drownking_trident");

        // 原代码：替换主手/副手三叉戟
        if (player.getInventory().getItemInMainHand().getType() == Material.TRIDENT) {
            player.getEquipment().setItemInMainHand(tridentItemStack);
        } else if (player.getInventory().getItemInOffHand().getType() == Material.TRIDENT) {
            player.getEquipment().setItemInOffHand(tridentItemStack);
        }
    }
}
