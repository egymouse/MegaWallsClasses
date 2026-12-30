package org.ajls.megawallsclasses;

import org.ajls.lib.advanced.BukkitTaskMap;
import org.ajls.megawallsclasses.advanced.SpiderEnergy;
import org.ajls.megawallsclasses.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.ajls.megawallsclasses.MyListener.*;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getScore;
import static org.bukkit.Bukkit.getServer;

public class EnergyAccumulate {
    static ArrayList<UUID> spiderAttacked = new ArrayList<>();
    //custom energy accumulate
    public static void addEnergy (Player player, int amount) {
        if (amount > 0) {
            MegaWallsClasses.addScore(player, "energy", amount);
            testSkillReady(player);  //包含了levelEqualsEnergy了
        }
        else if (amount < 0){
            MegaWallsClasses.addScore(player, "energy", amount);
            if (getEnergy(player) < PlayerDataManager.getPlayerData(player).getMaxEnergy()) {
                BukkitTaskUtils.cancelTask(player, player_activeSkillReady);
            }

            //之前如果是满能量取消能量累积，这里需要重新启动能量累积 同时testSkillReady如果可以也要启动，activeSuccess的取消能量累积就没必要了


            //之前>0的时候已经testSkillReady了，不需要再检擦
            levelEqualsEnergy(player);

        }
        else {
            // refresh
            if (getEnergy(player) < PlayerDataManager.getPlayerData(player).getMaxEnergy()) {
                BukkitTaskUtils.cancelTask(player, player_activeSkillReady);
            }
            InitializeClass.initializeAutoEnergyAccumulationFlexible(player);
            testSkillReady(player);

        }

    }

    public static int getEnergy(Player player) {
        return getScore(player, "energy");
    }

    public static boolean canActivateSkill(Player player) {
        return getEnergy(player) >= ClassEnum.getClassEnumByPlayer(player).customClass.getEnergyRequired();
    }


    public static HashMap<Integer, Integer> class_attackEnergy = new HashMap<>(Map.of());

    //attack others
    public static void attackEnergyAccumulate(Player damager) {
        ClassEnum classEnum = ClassEnum.getClassEnumByPlayer(damager);
        switch (ScoreboardsAndTeams.getScore(damager, "class")) {
            case 1:
                addEnergy(damager, 12);
                break;
            case 2:
                addEnergy(damager, 25);
                break;
            case 4:
                addEnergy(damager, 20);
                break;
            case 5:
                addEnergy(damager, 15);
                break;
            case 6:
                addEnergy(damager, 17);
                break;
            case 7:
                MegaWallsClasses.addScore(damager, "energy", 4);
                break;
            case 8:
                MegaWallsClasses.addScore(damager, "energy", 15);
                break;
            case 9:
                MegaWallsClasses.addScore(damager, "energy", 10);
                break;
            case 10:
                MegaWallsClasses.addScore(damager, "energy", 12);
                break;
            case 11:
//                UUID damagerUUID = damager.getUniqueId();
//                if (!tasks.containsKey(damagerUUID) && getScore(damager, "energy") < 100) {
//                    if (!spiderAttacked.contains(damagerUUID)) {
//                        spiderAttacked.add(damagerUUID);
//                    }
//                    else if (spiderAttacked.contains(damagerUUID)) {
//                        spiderAttacked.remove(damagerUUID);
//                        autoEnergyAccumulation(damager, 10, 20);
//                    }
//                }
                SpiderEnergy.increment(damager, 2, 10, 20);
//                MegaWallsClasses.addScore(damager, "energy", 20);
                break;
            case 12:
                ScoreboardsAndTeams.addScore(damager, "energy", 10);
                break;
            case 13:
                ScoreboardsAndTeams.addScore(damager, "energy", 16);
                break;
            case 14:
                addEnergy(damager, 10);
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
            case 15:
                addEnergy(damager, 6);
                break;
            case 18:
                addEnergy(damager, 20);
                break;
            case 28:
                addEnergy(damager, 10);
//                if (damager.getInventory().getItemInMainHand().getType() == Material.STICK) {
//                    MegaWallsClasses.addScore(damager, "energy", 7);
//                }
                SpiderEnergy.increment(damager, 2, 5, 20);
                break;
            case 30:
                addEnergy(damager, 12);
                break;
            case 31:
                addEnergy(damager, 12);  //之前是10D
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
            case 216:
                addEnergy(damager, 17);
                break;
            case 217:
                addEnergy(damager, 8);
                SpiderEnergy.increment(damager, 2, 4, 20);
                break;
            case 311:
                addEnergy(damager, 8);
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
        }

        if (classEnum == ClassEnum.PHOTOGRAPHER) {
            addEnergy(damager, 10);
        }
        else if (classEnum == ClassEnum.ANGEL) {
            addEnergy(damager, 10);
            SpiderEnergy.increment(damager, 2, 1, 20);
        }
        else if (classEnum == ClassEnum.BLIGHT) {
            addEnergy(damager, 20);
        }
        else if (classEnum == ClassEnum.ASSASSIN) {
            SpiderEnergy.increment(damager, 2, 4, 20);
        }
        else if (classEnum == ClassEnum.SHARK) {
            addEnergy(damager, 17);
        }
        testSkillReady(damager);
        //todo 代码设计太屎山了 全部改成addEnergy什么的，最好直接interface 直接用最爽了，implement的override好还是直接对Enum使用hashmap好呢？
        //todo 把能量写config里面，开局直接读取能量缓存到customClass内存里面，然后getEnergy什么的直接返回缓存的能量值，当然也可以直接override
    }

    //attacked by others
    public static void attackedEnergyAccumulate(Player player) {
        switch (ScoreboardsAndTeams.getScore(player, "class")) {
            case 1:
                MegaWallsClasses.addScore(player, "energy", 1);
                break;
        }
        testSkillReady(player);
    }
    // shoot others
    public static void shootEnergyAccumulate(Player damager) {
        UUID damagerUUID = damager.getUniqueId();
        ClassEnum classEnum = ClassEnum.getClassEnumByPlayer(damager);
        switch (ScoreboardsAndTeams.getScore(damager, "class")) {
            case 1:
                MegaWallsClasses.addScore(damager, "energy", 15);
                break;
            case 2:
                MegaWallsClasses.addScore(damager, "energy", 25);
//                herobrine_passive_skill_1(damager);
                break;
            case 3:
                MegaWallsClasses.addScore(damager, "energy", 20);
                break;
            case 4:
                MegaWallsClasses.addScore(damager, "energy", 20);
                break;
            case 5:
                MegaWallsClasses.addScore(damager, "energy", 22);
                break;
            case 6:
                MegaWallsClasses.addScore(damager, "energy", 15);
                break;
            case 7:
                MegaWallsClasses.addScore(damager, "energy", 18);
                break;
            case 8:
                MegaWallsClasses.addScore(damager, "energy", 15);
                break;
            case 9:
                MegaWallsClasses.addScore(damager, "energy", 15);
                break;
            case 10:
                MegaWallsClasses.addScore(damager, "energy", 20);
                break;
            case 11:
//                UUID damagerUUID = damager.getUniqueId();
//                if (!tasks.containsKey(damagerUUID) && getScore(damager, "energy") < 100) {
//                    if (!spiderAttacked.contains(damagerUUID)) {
//                        spiderAttacked.add(damagerUUID);
//                    }
//                    else if (spiderAttacked.contains(damagerUUID)) {
//                        spiderAttacked.remove(damagerUUID);
//                        autoEnergyAccumulation(damager, 10, 20);
//                    }
//                }
                SpiderEnergy.increment(damager, 2, 10, 20);
                break;
            case 12:
                ScoreboardsAndTeams.addScore(damager, "energy", 10);
                break;
            case 13:
                ScoreboardsAndTeams.addScore(damager, "energy", 15); //12 or 15
                break;
            case 14:
                addEnergy(damager, 10);
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
            case 15:
                addEnergy(damager, 16);
                break;
            case 18:
                addEnergy(damager, 20);
                break;
            case 28:
                addEnergy(damager, 10);
//                if (damager.getInventory().getItemInMainHand().getType() == Material.STICK) {
//                    MegaWallsClasses.addScore(damager, "energy", 7);
//                }
                SpiderEnergy.increment(damager, 2, 5, 20);
                break;
            case 30:
                addEnergy(damager, 12);
                break;
            case 31:
                addEnergy(damager, 8);
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
            case 216:
                addEnergy(damager, 17);
                break;
            case 217:
                addEnergy(damager, 8);
                SpiderEnergy.increment(damager, 2, 4, 20);
                break;
            case 311:
                addEnergy(damager, 10); //20
                SpiderEnergy.increment(damager, 2, 1, 20);
                break;
        }

        if (classEnum == ClassEnum.PHOTOGRAPHER) {
            addEnergy(damager, 10);
        }
        else if (classEnum == ClassEnum.ANGEL) {
            addEnergy(damager, 10);
            SpiderEnergy.increment(damager, 2, 1, 20);
        }
        else if (classEnum == ClassEnum.BLIGHT) {
            addEnergy(damager, 20);
        }
        else if (classEnum == ClassEnum.ASSASSIN) {
            SpiderEnergy.increment(damager, 2, 4, 20);
        }
        else if (classEnum == ClassEnum.SHARK) {
            addEnergy(damager, 17);
        }

        testSkillReady(damager);
    }

    //auto
    public static BukkitTaskMap<UUID> energyTask = new BukkitTaskMap<>();
    public static void autoEnergyAccumulation(Player player, int amount, int delay, boolean instant) {  //accumulate energy IF there is no task running
        BukkitScheduler scheduler = getServer().getScheduler();
        UUID playerUUID = player.getUniqueId();

        BukkitTask task ;
        if (!energyTask.contains(playerUUID)) {
            if (!instant) {
                task = scheduler.runTaskTimer(MegaWallsClasses.getPlugin(), () -> {
                    Player currentPlayer = Bukkit.getPlayer(playerUUID);
                    if(currentPlayer != null) {
                        MegaWallsClasses.addScore(currentPlayer, "energy", amount);
                        testSkillReady(currentPlayer);
                    }
                }, delay, delay);
            }
            else {
                task = scheduler.runTaskTimer(MegaWallsClasses.getPlugin(), () -> {
                    Player currentPlayer = Bukkit.getPlayer(playerUUID);
                    if(currentPlayer != null) {
                        MegaWallsClasses.addScore(currentPlayer, "energy", amount);
                        testSkillReady(currentPlayer);
                    }

                }, 0, delay);
            }

            energyTask.put(player.getUniqueId(), task);
        }

    }

    public static void autoEnergyAccumulation(Player player, int amount, int delay) {
        autoEnergyAccumulation(player, amount, delay, false);
    }

    public static void disableAutoEnergyAccumulation(Player player) {
        energyTask.remove(player.getUniqueId());
    }
}
