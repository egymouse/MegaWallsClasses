package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SupermanClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.NETHERITE_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.BLUE);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.BLUE);
        return boots;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.NETHER_STAR, 1);
        ItemStackU.setDisplayName(itemStack, "超能力者");
        return itemStack;
    }

    @Override
    public void initializePermanentPotionEffects(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, -1, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, -1, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, -1, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, -1, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, -1, 0, false, false));
    }
}
