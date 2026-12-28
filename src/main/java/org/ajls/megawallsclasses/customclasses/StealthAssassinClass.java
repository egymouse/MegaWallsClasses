package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.InitializeClass;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class StealthAssassinClass extends AbstractCustomClass{

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = new ItemStack(Material.AIR);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = new ItemStack(Material.AIR);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = new ItemStack(Material.AIR);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = new ItemStack(Material.AIR);
        return boots;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.CRYING_OBSIDIAN, 1);
        ItemStackU.setDisplayName(itemStack, "潜行刺客");
        return itemStack;
    }

    @Override
    public void initializePermanentPotionEffects(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, -1, 2, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, -1, 255, false, false));
    }
}
