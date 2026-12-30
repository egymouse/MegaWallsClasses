package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PlayerU;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.ScoreboardsAndTeams;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.ArrayList;
import java.util.UUID;

public class SharkClass extends AbstractCustomClass{

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.DIAMOND_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classSameItem(Material.IRON_HELMET);
        helmet.addEnchantment(Enchantment.RESPIRATION, 1);
        helmet.addEnchantment(Enchantment.AQUA_AFFINITY, 1);
        return helmet;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.classSameItem(Material.DIAMOND_BOOTS);
        boots.addEnchantment(Enchantment.PROTECTION, 2);
        boots.addEnchantment(Enchantment.DEPTH_STRIDER, 3);
        return boots;

    }

    @Override
    public ItemStack createSpeedPotion() {
        return getWaterBucket();
    }


    public static ItemStack getWaterBucket() {
       ItemStack waterBucket = new ItemStack(Material.WATER_BUCKET);
       ItemStackU.setStringPersistentData(waterBucket, NameSpacedKeys.ITEM_CATEGORY, CLASS_DIFF);
       return waterBucket;
    }

    public static HashMapInteger<UUID> bloodRageCount = new HashMapInteger<>();

    @Override
    public void tick(Player player) {
        ArrayList<Player> nearby = MyListener.getNearbyPlayers(player, 9, 114514, (main, other)->{
            return other.getHealth() < other.getMaxHealth()*0.55;
        });

        int count = nearby.size();
        bloodRageCount.put(player.getUniqueId(), count);

    }

    public static double getBloodRagePercentage(Player player){
        int count = bloodRageCount.get(player.getUniqueId());
        if (count > 4) count =4;
        return 1 + 0.16*count;
    }


    public static void fillWater(Player player, int length){
        length = 7;
        Location location = player.getLocation();
        BukkitScheduler scheduler = Bukkit.getServer().getScheduler();
        int radius = length/2;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                location.clone().offset(x,0,z);
                if (location.getBlock().getType() == Material.AIR) {
                    location.getBlock().setType(Material.WATER);
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (PlayerU.isPlayer2PlayableEnemy(player, p)) {
                            MyListener.addHealth(p, player, -1);
                        }
                    }
                    scheduler.runTaskLater(MegaWallsClasses.getPlugin(), () -> {
                        location.getBlock().setType(Material.AIR);
                    }, 5*20);
                }
            }
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 5, 1, true, true));
    }

}

