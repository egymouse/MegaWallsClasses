package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public class BlightClass extends AbstractCustomClass{
    public static BukkitTaskMap<UUID> dash = new BukkitTaskMap<>();

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classSameItem(Material.SHROOMLIGHT, false);
        helmet.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
        helmet.addUnsafeEnchantment(Enchantment.BINDING_CURSE, 1);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.classSameItem(Material.LEATHER_CHESTPLATE);
        ItemStackU.setLeatherArmorColor(chestplate, Color.GRAY);
        chestplate.addEnchantment(Enchantment.PROTECTION, 3);  //2
        return chestplate;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.classSameItem(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.GRAY);
        leggings.addEnchantment(Enchantment.PROTECTION, 3);  //2
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.classSameItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.GRAY);
        boots.addEnchantment(Enchantment.PROTECTION, 3);  //2
        return boots;

    }


    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.GOLDEN_HOE);
        classSword.addUnsafeEnchantment(Enchantment.SHARPNESS, 11); //1
        return classSword;
    }


    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.HONEY_BOTTLE, 1); //todo 用resin更好但是那是1.21.4
        ItemStackU.setDisplayName(itemStack, "枯萎者");
        return itemStack;
    }

    @Override
    public boolean tryActiveSkillJudge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        if (dash.remove(player.getUniqueId()) != null) {
            player.removePotionEffect(PotionEffectType.SPEED);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 0, true, true));
            Cooldown.player_activeSkill1Cooldown.put(player.getUniqueId(), 50);
            return false;
        }
        return true;
    }

    @Override
    public boolean activeSkill(Player player) {
        if (Cooldown.player_activeSkill1Cooldown.containsKey(player)) { return false; }

        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 114514, 4, true, true));
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimer(MegaWallsClasses.getPlugin(), () -> {
            EnergyAccumulate.addEnergy(player, -1);
            if (EnergyAccumulate.getEnergy(player) > 0) {

            }
            else {
                dash.remove(player.getUniqueId());
                player.removePotionEffect(PotionEffectType.SPEED);
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 0, true, true));
                Cooldown.player_activeSkill1Cooldown.put(player.getUniqueId(), 50);
            }
        }, 0, 1);  //3
        dash.put(player.getUniqueId(), bukkitTask);
        return true;
    }

}
