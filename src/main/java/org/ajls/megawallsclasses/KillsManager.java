package org.ajls.megawallsclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.ScoreboardU;
import org.ajls.megawallsclasses.classsystem.ConfigManager;
import org.ajls.megawallsclasses.customclasses.AngelClass;
import org.ajls.megawallsclasses.customclasses.PhotographerClass;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.*;

import static org.ajls.megawallsclasses.GameManager.witherDeadTeams;
import static org.ajls.megawallsclasses.GamemodeUtils.isPlayerPlayable;
import static org.ajls.megawallsclasses.MegaWallsClasses.plugin;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.*;
import static org.bukkit.Bukkit.getPlayer;
import static org.bukkit.Bukkit.getScheduler;

public class KillsManager {
//    public static HashMap<UUID, Integer> player_attackedTimes = new HashMap<>(); //check if the player haven't receive new attacks
    public static HashMap<UUID, Integer> player_deaths = new HashMap<>();// record player deaths used to identify whether the action happened on this death
    public static HashMap<UUID, ArrayList<UUID>> player_damagers = new HashMap<>(); //record the damager of the player
    public static HashMap<UUID, Integer> player_finalKills = new HashMap<>();//record the final kills of a player
    public static HashMap<UUID, Integer> player_finalAssists = new HashMap<>();
    public static HashMap<UUID, Integer> player_kills = new HashMap<>();//record the final kills of a player
    public static HashMap<UUID, Integer> player_assists = new HashMap<>();
    public static ArrayList<UUID> finalDeathPlayers = new ArrayList<>(); //record the players that have died finally
    public static void registerPlayerHit(Player player, Player damager) {
        if (isPlayerPlayable(damager)) {
            ArrayList<UUID> damagers = new ArrayList<>();
            UUID playerUUID = player.getUniqueId();
            UUID damagerUUID = damager.getUniqueId();
            if (player_damagers.containsKey(player.getUniqueId())) {
                damagers = player_damagers.get(playerUUID);
            }
//            int newAttackedTime = 0;
//            if (player_attackedTimes.containsKey(playerUUID)) { //attacked before
//
//                newAttackedTime = player_attackedTimes.get(playerUUID) + 1;
//                player_attackedTimes.put(playerUUID, newAttackedTime);
//            }
//            else {//haven't attacked before
//                newAttackedTime = 1;
//                player_attackedTimes.put(player.getUniqueId(), 1);
//            }
            damagers.add(damagerUUID);
            player_damagers.put(playerUUID, damagers);
            int deaths;
            if (player_deaths.containsKey(playerUUID)) {
                deaths = player_deaths.get(playerUUID);
            } else {
                deaths = 0;
            }
//            player.sendMessage(damager.getName());
            BukkitScheduler bukkitScheduler = getScheduler();
//            int finalNewAttackedTime = newAttackedTime;
            bukkitScheduler.scheduleSyncDelayedTask(plugin, () -> {  //todo 改成时间戳 死亡时直接查看时间戳就行
//                if (player_attackedTimes.get(playerUUID).equals(finalNewAttackedTime)) {
//                player_damager.remove(playerUUID);
                int newDeaths = 0;
                if (player_deaths.containsKey(playerUUID)) {
                    newDeaths = player_deaths.get(playerUUID);
                }
                if (newDeaths == deaths) { //player haven't died during 15 s
                    ArrayList<UUID> latestDamagers = player_damagers.get(playerUUID);
                    latestDamagers.removeFirst();
                    player_damagers.put(playerUUID, latestDamagers);
//                    player.sendMessage("15s passed");
                }
//                }
            }, 300L);
        }
    }

    public static void registerPlayerDeath(Player player) {
        UUID playerUUID = player.getUniqueId();
        String teamName = ScoreboardU.getPlayerTeamName(player, true);

        HashSet<UUID> huskUUIDs = PhotographerClass.husk_enemy.removeByValue(playerUUID);
        for (UUID huskUUID : huskUUIDs) {

            PhotographerClass.PhotographInfo photographInfo = PhotographerClass.husk_photo.remove(huskUUID);
            UUID josephUUID = photographInfo.getJosephUUID();

            Cooldown.player_activeSkill1Cooldown.remove(josephUUID);
            PhotographerClass.joseph_husk.remove(josephUUID);

            Skeleton skeleton = (Skeleton) Bukkit.getEntity(huskUUID);
            if (skeleton != null) {
                skeleton.remove();
            }
            Player joseph = Bukkit.getPlayer(josephUUID);
            if (joseph != null) {
                ItemStackU.setLeatherArmorColor(joseph.getInventory().getChestplate(), Color.GRAY);
                ItemStackU.setLeatherArmorColor(joseph.getInventory().getLeggings(), Color.GRAY);
                ItemStackU.setLeatherArmorColor(joseph.getInventory().getBoots(), Color.GRAY);
            }

        }


        if (!finalDeathPlayers.contains(playerUUID) && witherDeadTeams.contains(teamName) && !MegaWallsClasses.speedMode) {
            finalDeathPlayers.add(playerUUID);
            Inventory enderChest = player.getEnderChest();
            for (int i = 0; i < enderChest.getSize(); i++) {
                ItemStack item = enderChest.getItem(i);
                if (item != null) {
                    enderChest.clear(i);
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                }
            }
        }
        if (player_deaths.containsKey(playerUUID)) {
            player_deaths.put(playerUUID, player_deaths.get(playerUUID) + 1);
        }
        else {
            player_deaths.put(playerUUID, 1);
        }
        ArrayList<UUID> damagers = new ArrayList<>();
        if (player_damagers.containsKey(playerUUID)) {
            damagers = player_damagers.get(playerUUID);
        }
//        ArrayList<Integer> unplayableDamagersIndex = new ArrayList<>();


        /*
        for (int i = damagers.size() - 1; i >= 0; i--) {
            //check if damager playable, else remove
            UUID damagerUUID = damagers.get(i);
            Player damager = Bukkit.getPlayer(damagerUUID);
            if (finalDeathPlayers.contains(damagerUUID)) {
//                unplayableDamagersIndex.add()
                damagers.remove(i);
            }
        }
         */

        //todo 疾速模式根据玩家死亡作为timestamp来 显示击杀但是不给复活后的击杀
        if (damagers.size() > 0) {
            UUID killerUUID = damagers.getLast(); // the last alive player to attack him
            Player killer = getPlayer(killerUUID);
            //strength
            switch (ClassU.getClassEnum(killer)) {
                case HEROBRINE -> {
                    killer.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 120, 0, true, true));
                }
                case DREAD_LORD -> {
                    killer.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 140, 0, true, true));
                    killer.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 120, 0, true, true));
                }
                case WITHER_KNIGHT -> {
                    MyListener.addHealth(killer, 2);
                    FoodAndSaturation.addSaturation(killer, 3);
                }
                case SHARK -> {
                    FoodAndSaturation.addFoodLevel(killer, 4);
                    MyListener.addHealth(killer, 3);
                }

            }
            //strength end
            if (witherDeadTeams.contains(teamName) || MegaWallsClasses.speedMode) {
                addFinalKill(killer);
            }
            else {
                addKill(killer);
            }
            HashSet<UUID> damagersSet = new HashSet<>(damagers);

            for (UUID damagerUUID : damagersSet) {
                Player damager = Bukkit.getPlayer(damagerUUID);
                ClassEnum damagerClassEnum = ClassEnum.getClassEnumByPlayer(damager);
                if (AngelClass.divineInterventionActivated.containsKey(damagerUUID)) {
                    AngelClass.divineInterventionActivated.remove(damagerUUID);

                    if (damager != null) {
                        damager.setHealth(12);
                        damager.setInvulnerable(false);
                        damager.sendMessage(ChatColor.GOLD + "回光返照");
                        damager.sendTitle(ChatColor.GOLD + "回光返照", "");
                        damager.removePotionEffect(PotionEffectType.GLOWING);
                    }
                }
                if (damagerClassEnum == ClassEnum.ANGEL) {
                    int oldValue = AngelClass.generous.pageUp(damagerUUID);
//                    Bukkit.broadcastMessage(oldValue + "之前杀人次数");
                    if (oldValue >= 1) {
                        AngelClass.generous(damager);
                    }
                }
            }


            damagersSet.remove(killerUUID);  //killer don't count as assist
            for (UUID uuid : damagersSet) {
                Player assister = getPlayer(uuid);


                switch (ClassU.getClassEnum(killer)) {
                    case SHARK -> {
                        FoodAndSaturation.addFoodLevel(killer, 2);
                        MyListener.addHealth(killer, 4);
                    }

                }

                if (witherDeadTeams.contains(teamName) || MegaWallsClasses.speedMode) {
                    addFinalAssist(assister);
                }
                else {
                    addAssist(uuid);
                }
            }

            if (witherDeadTeams.contains(teamName) || MegaWallsClasses.speedMode) {
                Bukkit.broadcastMessage(getPlayerTeamColor(player)+player.getDisplayName() + ChatColor.DARK_AQUA + " has been killed by " + getPlayerTeamColor(killer) + killer.getDisplayName() + ChatColor.RED + " FINAL KILL!");
            }
            else {
                Bukkit.broadcastMessage(getPlayerTeamColor(player)+player.getDisplayName() + ChatColor.DARK_AQUA + " has been killed by " + getPlayerTeamColor(killer) + killer.getDisplayName());
            }
        }
        else {
            if (witherDeadTeams.contains(teamName) || MegaWallsClasses.speedMode) {
                Bukkit.broadcastMessage(getPlayerTeamColor(player)+player.getDisplayName() + ChatColor.DARK_AQUA + " has died " + ChatColor.RED + "FINAL DEATH!");
            }
            else {
                Bukkit.broadcastMessage(getPlayerTeamColor(player)+player.getDisplayName() + ChatColor.DARK_AQUA + " has died");
            }
        }


        player_damagers.remove(playerUUID);
    }

    static void addFinalKill(Player player) {
        UUID playerUUID = player.getUniqueId();
        if (player_finalKills.containsKey(playerUUID)) {
            int newVal = player_finalKills.get(playerUUID) + 1;
            player_finalKills.put(playerUUID, newVal);
//            updateFinalKills(player);

        }
        else {
            player_finalKills.put(playerUUID, 1);
//            updateFinalKills(player);
        }

        ConfigManager.addTotalFinalKills(player);
        ConfigManager.updateMaxTotalFinalKills(playerUUID);


        ScoreboardU.setScore(player, "final_kills", player_finalKills.get(playerUUID));
    }

    static void addFinalAssist(Player player) {
        UUID playerUUID = player.getUniqueId();
        if (player_finalAssists.containsKey(playerUUID)) {
            player_finalAssists.put(playerUUID, player_finalAssists.get(playerUUID) + 1);
//            updateFinalAssists(player);
        }
        else {
            player_finalAssists.put(playerUUID, 1);
//            updateFinalAssists(player);
        }
    }

    public static void addKill(Player player) {
        UUID playerUUID = player.getUniqueId();
        if (player_kills.containsKey(playerUUID)) {
            player_kills.put(playerUUID, player_kills.get(playerUUID) + 1);
//            updateFinalKills(player);
        }
        else {
            player_kills.put(playerUUID, 1);
//            updateFinalKills(player);
        }


        ScoreboardU.setScore(player, "kills", player_kills.get(playerUUID));
    }

    public static void resetKills(Player player) {
        player_kills.remove(player.getUniqueId());
        ScoreboardU.resetScore(player, "kills");
    }

    public static void resetFinalKills(Player player) {
        player_finalKills.remove(player.getUniqueId());
        ScoreboardU.resetScore(player, "final_kills");
    }

    static void addAssist(UUID playerUUID) {
        if (player_assists.containsKey(playerUUID)) {
            player_assists.put(playerUUID, player_assists.get(playerUUID) + 1);
//            updateFinalAssists(player);
        }
        else {
            player_assists.put(playerUUID, 1);
//            updateFinalAssists(player);
        }
    }
    static void addAssist(Player player) {
        if (player == null) return;
        UUID playerUUID = player.getUniqueId();
        addAssist(playerUUID);

    }


    public static void showEveryTeamFinalKill(Player player) {
        int blue_fk = 0;
        int red_fk = 0;
        for (UUID playerUUID : player_finalKills.keySet()) {
            Player player_final = getPlayer(playerUUID);
            if (isPlayerPlayable(player_final)) {
                String teamName = getPlayerTeamName(getPlayer(playerUUID));
                if (teamName.equals("blue_team")) {
                    blue_fk = blue_fk + player_finalKills.get(playerUUID);
                }
                else if (teamName.equals("red_team")) {
                    red_fk = red_fk + player_finalKills.get(playerUUID);
                }
            }
        }
        UUID playerUUID = player.getUniqueId();
        int your_fk = 0;
        if (player_finalKills.containsKey(playerUUID)) {
            your_fk = player_finalKills.get(playerUUID);
        }
        player.sendMessage("fk:");
        player.sendMessage(getPlayerTeamColor(player) + "You: " + your_fk);
        player.sendMessage(ChatColor.BLUE + "Blue: " + blue_fk);
        player.sendMessage(ChatColor.RED + "Red: " + red_fk);
    }
}
