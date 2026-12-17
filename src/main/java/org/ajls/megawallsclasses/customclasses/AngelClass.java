package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.advanced.HaxhMap;
import org.ajls.lib.advanced.hashMap.HaxhMapTimes;
import org.ajls.lib.collections.HashBiSetMultimap;
import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;

public class AngelClass extends AbstractCustomClass{


//    public static TimestampMap<UUID> divineInterventionReady = new TimestampMap<>();
    public static TimestampMap<UUID> divineInterventionActivated = new TimestampMap<>();
    public static TimestampMap<UUID> divineInterventionCooldown = new TimestampMap<>();

    public static HashMapInteger<UUID> generous = new HashMapInteger<>(1);

    public static HashMap<UUID, DisciplineInfo> disciplineInfoHashMap = new HashMap<UUID, DisciplineInfo>();
    //todo lib加一个victim, damager, times的map（map嵌套map)


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classItem(Material.GOLDEN_HELMET);
        helmet.addEnchantment(Enchantment.PROTECTION, 2);
        return helmet;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.classItem(Material.DIAMOND_LEGGINGS);
        leggings.addEnchantment(Enchantment.PROTECTION, 2);
        leggings.addEnchantment(Enchantment.PROJECTILE_PROTECTION, 2);
        return leggings;
    }

    @Override
    public void initializePermanentPotionEffects(Player player) {
        if (!Cooldown.player_passiveSkill1Cooldown.containsKey(player.getUniqueId())) {
            Cooldown.player_passiveSkill1Cooldown.put(player.getUniqueId(), 60*20);
        }

        divineInterventionCooldown.remove(player.getUniqueId());
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.LIGHT_WEIGHTED_PRESSURE_PLATE, 1);
        ItemStackU.setDisplayName(itemStack, "天使");
        return itemStack;
    }

    @Override
    public boolean activeSkill(Player player) {
        EnergyAccumulate.addEnergy(player, -100);
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 0, true, true));
        Cooldown.player_activeSkillCooldown.put(player.getUniqueId(), 120);
        player.sendMessage(ChatColor.GOLD + "神圣干预");
        return true;
    }
    public static int getDivineInterventionCooldownOffset() {
        return 60*20;
    }


    public static void tryAddDiscipline(Player angel, Player enemy) {
        if (Cooldown.player_passiveSkill2Cooldown.containsKey(angel.getUniqueId())) {return;}
        UUID angelUUID = angel.getUniqueId();
        UUID enemyUUID = enemy.getUniqueId();
        DisciplineInfo disciplineInfo;
         if (disciplineInfoHashMap.containsKey(angelUUID)) {
            disciplineInfo = disciplineInfoHashMap.get(angelUUID);
            if (disciplineInfo.getDamagerUUID() != enemyUUID) {
                disciplineInfo.setDamagerUUID(enemyUUID);
                disciplineInfo.setTimes(1);
            }
            else {
                int times = disciplineInfo.getTimes();
                if (times >= 3) {
                    disciplineInfoHashMap.remove(angelUUID);
                    Cooldown.player_passiveSkill2Cooldown.put(angelUUID, 10*20);
                    angel.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 4*20, 0, true, true));
                    angel.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 4*20, 1, true, true));
                    angel.sendMessage("惩戒");
                }
                else {
                    disciplineInfo.setTimes(times+1);
                }
            }
        }
        else {
            disciplineInfo = new DisciplineInfo(enemyUUID, 1);
            disciplineInfoHashMap.put(angelUUID, disciplineInfo);
        }
    }


    public static class DisciplineInfo {
        public int getTimes() {
            return times;
        }

        public void setTimes(int times) {
            this.times = times;
        }

        public UUID getDamagerUUID() {
            return damagerUUID;
        }

        public void setDamagerUUID(UUID damagerUUID) {
            this.damagerUUID = damagerUUID;
        }

        UUID damagerUUID;
        int times;
        DisciplineInfo(UUID damagerUUID, int times) {
            this.damagerUUID = damagerUUID;
            this.times = times;
        }



    }

    public static void generous(Player player) {
        MyListener.addHealth(player, 12);
        player.sendMessage(ChatColor.RED + "慷慨");
    }
}
