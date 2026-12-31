package org.ajls.megawallsclasses.customclasses;

import io.papermc.paper.math.FinePosition;
import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.collection.NestedMap;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.MergedLibTask;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PlayerU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.UUID;

public class SharkClass extends AbstractCustomClass{

    public static NestedMap<Location, UUID, WaterDataTask> waterPlayerWaterDataTaskMap = new NestedMap<>();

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
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.WATER_BUCKET, 1);
        ItemStackU.setDisplayName(itemStack, "鲨鱼");
        return itemStack;
    }

    @Override
    public ItemStack createSpeedPotion() {
        return getWaterBucket();
    }

    public static String SHARK_WATER_BUCKET = "shark_water_bucket";

    public static ItemStack getWaterBucket() {
       ItemStack waterBucket = new ItemStack(Material.WATER_BUCKET);
       ItemStackU.setStringPersistentData(waterBucket, NameSpacedKeys.ITEM_CATEGORY, CLASS_DIFF);
       ItemStackU.setStringPersistentData(waterBucket, NameSpacedKeys.ITEM_MARK, SHARK_WATER_BUCKET);
       ItemStackModify.setClassItem(waterBucket);
       return waterBucket;
    }

    // //处理左键弓这些是不是activeskill而不是恶灵骑士
    public boolean tryActiveSkillJudge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        if (activeSkillType == MyListener.ActiveSkillTypeEnum.BOW) {
            if (!Cooldown.hasCooldown(player, ClassEnum.SHARK, Cooldown.CooldownType.ACTIVE_1)) {
                Location blockLocation = player.getLocation().toBlockLocation();
                blockLocation.setYaw(0);
                blockLocation.setPitch(0);
                if (waterPlayerWaterDataTaskMap.containsKey(blockLocation, player.getUniqueId())) {
                    Vector vector = player.getLocation().getDirection().multiply(2);
                    vector.setY(Math.abs(vector.getY()));
                    player.setVelocity(vector);
                    Cooldown.setCooldown(player, ClassEnum.SHARK, Cooldown.CooldownType.ACTIVE_1, 15*20);
                }
            }
            return false;
        }
        else {
            return true;
        }
    }

    @Override
    public boolean activeSkill(Player player) {
        removeEnergyRequired(player);
        fillWater(player, true, player.getLocation());
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 5, 1, true, true));

        for (int i = 0 ; i < player.getInventory().getSize(); i ++) {
            ItemStack itemStack = player.getInventory().getItem(i);
            if (SharkClass.SHARK_WATER_BUCKET.equals(ItemStackU.getStringPersistentData(itemStack, NameSpacedKeys.ITEM_MARK))) {
                itemStack.setType(Material.WATER_BUCKET);
                break;
            }
        }

        return true;
    }

    public static HashMapInteger<UUID> bloodRageCount = new HashMapInteger<>();

    @Override
    public void tick(Player player) {
        ArrayList<Player> nearby = MyListener.getNearbyPlayers(player, 9, 114514, (main, other)->{
            return other.getHealth() < other.getMaxHealth()*0.55;
        });

        int count = nearby.size();
        bloodRageCount.put(player.getUniqueId(), count);


        if (player.getLocation().getBlock().getType() == Material.WATER) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 100, 0, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0, true, true));
        }

    }

    public static double getBloodRagePercentage(Player player){
        int count = bloodRageCount.get(player.getUniqueId());
        if (count > 4) count =4;
        return 1 + 0.16*count;
    }


    public static void fillWater(Player player, boolean isActive, Location location){
        int length = 3;
        if (isActive){
            length=7;
        }

        Location blockLocation = location.toBlockLocation();
        blockLocation.setYaw(0);
        blockLocation.setPitch(0);
        BukkitScheduler scheduler = Bukkit.getServer().getScheduler();
        UUID uuid = player.getUniqueId();
        int currentTick = Bukkit.getCurrentTick();
        int radius = length/2;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Location detectLocation = blockLocation.clone().add(x,0,z);

                if (detectLocation.getBlock().getType() == Material.AIR) {
                    for (int y = 0; y >= -radius; y--) {
                        if (detectLocation.clone().add(0, -1, 0).getBlock().getType() != Material.AIR) {
                            setWater(player, detectLocation, isActive);
                            break;
                        }
                        detectLocation.add(0, -1, 0);
                    }
                }
                else {
                    for (int y = 1; y <= radius; y++) {
                        detectLocation.add(0, 1, 0);
                        if (detectLocation.getBlock().getType() == Material.AIR) {
                            setWater(player, detectLocation, isActive);
                            break;
                        }
                    }
                }
            }
        }
    }


    public static void setWater(Player player, Location blockLocation, boolean doDamage){
        blockLocation.getBlock().setType(Material.WATER, false);

        if (waterPlayerWaterDataTaskMap.containsKey(blockLocation, player.getUniqueId())) {
            WaterDataTask waterDataTask = waterPlayerWaterDataTaskMap.get(blockLocation, player.getUniqueId());
            LibScheduler.updateTask(waterDataTask, Bukkit.getCurrentTick() + 100);
        }
        else {
            WaterDataTask waterDataTask = new WaterDataTask(blockLocation, player.getUniqueId());
            waterPlayerWaterDataTaskMap.put(blockLocation, player.getUniqueId(), waterDataTask);
        }



        if (doDamage){
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (PlayerU.isPlayer2PlayableEnemy(player, p)) {
                    if (p.getLocation().toBlockLocation().equals(blockLocation)) {
                        MyListener.addHealth(p, player, -1);
                    }
                }
            }
        }
    }


    public static class WaterDataTask extends MergedLibTask {
        UUID sharkUUID;
        Location location;
        WaterDataTask(Location location, UUID sharkUUID) {
            this.sharkUUID = sharkUUID;
            this.location = location;
            setInt(Bukkit.getCurrentTick()+100);
            LibScheduler.registerTask(this);
        }

        @Override
        public void run() {
            LibScheduler.unregisterTask(this);
            waterPlayerWaterDataTaskMap.remove(location, sharkUUID);
            if (!waterPlayerWaterDataTaskMap.containsKey(location)) {
                location.getBlock().setType(Material.AIR, false);  //todo 放水收到更新会流走，不得已才这样的
            }
        }
    }

}

