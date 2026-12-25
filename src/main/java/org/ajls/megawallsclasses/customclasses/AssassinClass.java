package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.collections.NestedMap;
import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.scheduler.MergedLibTask;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.Cooldown;
import org.ajls.megawallsclasses.PassiveSkills;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class AssassinClass extends AbstractCustomClass{


    public static HashMap<UUID, ArrayList<MergedLibTask>>

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.DIAMOND_SWORD);
        classSword.addEnchantment(Enchantment.SHARPNESS, 1);
        return classSword;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_BOOTS);
        boots.addEnchantment(Enchantment.PROTECTION, 1);
        boots.addEnchantment(Enchantment.FEATHER_FALLING, 2);
        boots.addEnchantment(Enchantment.BLAST_PROTECTION, 2);
        return boots;

    }

    @Override
    public ItemStack createSpeedPotion() {
        return new ItemStack(Material.AIR, 1);
//        return ClassItemFactory.speedPotion(
//                getSpeedPotionDurationTicks(),
//                getSpeedPotionAmplifier(),
//                getSpeedPotionAmount()
//        );
    }


    @Override
    public ItemStack createHealthPotion() {
        ItemStack itemStack = new ItemStack(Material.POTION, 5);
        itemStack.getItemMeta().setMaxStackSize(5);
        PotionMeta  meta = (PotionMeta) itemStack.getItemMeta();
        meta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 1, 120, false, true), true);
        meta.addCustomEffect(new PotionEffect(PotionEffectType.REGENERATION, 2, 120, false, true), true);
        return itemStack;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.BLACK_STAINED_GLASS, 1);
        ItemStackU.setDisplayName(itemStack, "刺客");
        return itemStack;
    }

    @Override
    public boolean activeSkill(Player player) {
        UUID uuid = player.getUniqueId();
        Cooldown.player_activeSkillCooldown.put(uuid, 12*20);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 12*20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 12*20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 12*20, 0, false, false));
        PassiveSkills.hide_armor(player);
        return true;

    }


    public static class AssassinMergedLibTask extends MergedLibTask {
        public int getDamage() {
            return damage;
        }

        public void setDamage(int damage) {
            this.damage = damage;
        }

        public int damage;


    }





}
