package org.ajls.megawallsclasses;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.ajls.lib.advanced.BukkitTaskMap;
import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.collection.NestedMap;
import org.ajls.lib.collection.TimestampMap;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.customclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.text.DecimalFormat;
import java.util.*;

import static org.ajls.megawallsclasses.MyListener.n5ll_invisibility;
import static org.ajls.megawallsclasses.MyListener.warden_sensorAmount;

public class Cooldown {
    public static enum CooldownType {
        ACTIVE_1,
        PASSIVE_1,
        PASSIVE_2,
        GATHERING_1,
    }

    public static NestedMap<UUID, ClassEnum, Integer> getCooldown(CooldownType cooldownType){
        switch (cooldownType){
            case ACTIVE_1 -> {
                return activeSkill1Cooldown;
            }
            case PASSIVE_1 -> {
                return passiveSkill1Cooldown;
            }
            case PASSIVE_2 -> {
                return passiveSkill2Cooldown;
            }
            case GATHERING_1 -> {
                return gatheringSkill1Cooldown;
            }
        }
        return null;
    }

    public static HashMap<UUID, Integer> getCooldownMap(CooldownType cooldownType){
        switch (cooldownType){
            case ACTIVE_1 -> {
                return player_activeSkill1Cooldown;
            }
            case PASSIVE_1 -> {
                return player_passiveSkill1Cooldown;
            }
            case PASSIVE_2 -> {
                return player_passiveSkill2Cooldown;
            }
            case GATHERING_1 -> {
                return player_gatheringSkill1Cooldown;
            }
        }
        return null;
    }

    public static void setCooldown(Player player, ClassEnum classEnum, CooldownType cooldownType, int cooldown) {
        HashMap<UUID, Integer> cooldownMap = getCooldownMap(cooldownType);
        if (cooldown > 0) {
            cooldownMap.put(player.getUniqueId(), cooldown);
        }
    }

    public static int getCooldown(Player player, ClassEnum classEnum, CooldownType cooldownType) {
        HashMap<UUID, Integer> cooldownMap = getCooldownMap(cooldownType);
        return cooldownMap.getOrDefault(player.getUniqueId(), 0);
    }

    public static boolean hasCooldown(Player player, ClassEnum classEnum, CooldownType cooldownType) {
        return getCooldown(player, classEnum, cooldownType) > 0;
    }

    public static NestedMap<UUID, ClassEnum, Integer> activeSkill1Cooldown = new NestedMap<>();
    public static NestedMap<UUID, ClassEnum, Integer> passiveSkill1Cooldown = new NestedMap<>();
    public static NestedMap<UUID, ClassEnum, Integer> passiveSkill2Cooldown = new NestedMap<>();
    public static NestedMap<UUID, ClassEnum, Integer> gatheringSkill1Cooldown = new NestedMap<>();

    public static HashMap<UUID, Integer> player_activeSkill1Cooldown = new HashMap<>();
    public static HashMap<UUID, Integer> player_passiveSkill1Cooldown = new HashMap<>();
    public static HashMap<UUID, Integer> player_passiveSkill2Cooldown = new HashMap<>();
    public static HashMap<UUID, Integer> player_gatheringSkill1Cooldown = new HashMap<>();

    public static ArrayList<HashMap<UUID, Integer>> playerCooldowns = new ArrayList<>();//Arrays.asList(player_passiveSkill1Cooldown, player_passiveSkill2Cooldown) // {{
//        add(player_passiveSkill1Cooldown);
//        add(player_passiveSkill2Cooldown);
//    }};

    public static BukkitTaskMap<UUID> player_cooldownTask = new BukkitTaskMap<>();
//    public static boolean isNotInCooldown(int time, int cooldown) {
//        return (time - org.ajls.megawallsclasses.MegaWallsClasses.time) >= cooldown;
//    }

    public static void registerCooldowns() {
        Cooldown.playerCooldowns.add(Cooldown.player_activeSkill1Cooldown);
        Cooldown.playerCooldowns.add(Cooldown.player_passiveSkill1Cooldown);
        Cooldown.playerCooldowns.add(Cooldown.player_passiveSkill2Cooldown);
        Cooldown.playerCooldowns.add(Cooldown.player_gatheringSkill1Cooldown);

//        BukkitScheduler scheduler = MegaWallsClasses.getPlugin().getServer().getScheduler();
//        scheduler.runTaskLater(MegaWallsClasses.getPlugin(), () -> {
//
//        }, 1);
    }

    public static void removeCooldown(HashMap<UUID, Integer> hashMap, int amount, int index) {
//        registerCooldowns();
//        if (!playerCooldowns.contains(player_passiveSkill1Cooldown)) {
//            registerCooldowns();
//        }

//        for (HashMap<UUID, Integer> skillCooldown : playerCooldowns) {
//
//        }
        for (UUID uuid : new ArrayList<>(hashMap.keySet())) {

            int cooldown = hashMap.get(uuid);
            cooldown = cooldown - amount;
            if (cooldown <= 0) {
                hashMap.remove(uuid);  //todo Exception in thread "main" java.util.ConcurrentModificationException  用iterator或者removeif试试
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    int classIndex = ClassU.getClass(player);
                    ClassEnum classEnum = ClassEnum.getClassEnumByPlayer(player);
                    if (index == 1) {  //passive1
                        switch (classIndex) {
                            case 5: //null
                                int null_mode = PassiveSkills.nullInvisibilityMode.get(uuid);
//                                PassiveSkills.null_invisibility_mode.pageUp(uuid); //switch mode

                                 if (null_mode == 0) {
                                    PassiveSkills.null_passive_skill_1(player);
                                    n5ll_invisibility.decrement(uuid);  //剩余次数，不用检查是否为0，因为下面代码如果是0的话就不会激活130的冷却
                                    hashMap.put(uuid, 70);
                                     PassiveSkills.nullInvisibilityMode.switchMode(uuid); //下面再switchMode就bug了，所以放到这个分支这里
                                }
                                else {
                                    PassiveSkills.null_passive_skill_disable(player, 0);  //这里已经把null的mode改成0了，下面再switchMode就改回1 就bug了
                                    if (MyListener.n5ll_invisibility.get(uuid) > 0) {
                                        hashMap.put(uuid, 130);
                                    }
                                }

//                                if (player.getHealth() < 16) {
//                                    PassiveSkills.null_passive_skill_1(player);
//                                }
                                break;
                        }
                        if (classEnum == ClassEnum.ANGEL) {
                            MyListener.addHealth(player, 4);
                            player.sendMessage(ChatColor.YELLOW + "光环治疗4hp");
                            Cooldown.player_passiveSkill1Cooldown.put(uuid, 60*20);
                        }
                        else if (classEnum == ClassEnum.CAVE_SPIDER) {
                            CaveSpiderClass.caveSpiderVenom.put(uuid, 0);
                        }
                    }
                    else if (index == 2) { //passive 2
                        switch (classIndex) {
//                            case 5: //null
//                                if (PassiveSkills.null_invisibility_mode.get(uuid) == 0) {
//
//                                }
//                                if (player.getHealth() < 16) {
//                                    PassiveSkills.null_passive_skill_1(player);
//                                }
//                                break;
                            case 18:  //squid
                                if (player.getHealth() < 18) {
                                    PassiveSkills.squid_passive_skill_2(player);
                                }
                                break;
                            case 30:
                                if (MyListener.warden_sensorAmount.get(uuid) < WardenClass.WARDEN_MAX_SENSOR_COUNT) {
                                    warden_sensorAmount.increment(uuid);
//                                    player.sendMessage(ChatColor.GREEN + "你获得了一个感应器");
                                    boolean found = false;
                                    for (int i = 0; i < player.getInventory().getSize(); i++) {
                                        ItemStack playerItem = player.getInventory().getItem(i);
                                        if (playerItem != null) {
                                            String itemType = ItemStackU.getStringPersistentData(playerItem, NameSpacedKeys.ITEM_TYPE);
                                            if (itemType != null){
                                                if (itemType.equals("warden_sensor")) {
                                                    if (!found) {
                                                        found = true;
//                                                        playerItem.setType(Material.SCULK_SENSOR);
//                                                        playerItem.setAmount(MyListener.warden_sensorAmount.get(uuid));
                                                        ItemStack item = new ItemStack(Material.SCULK_SENSOR);
                                                        ItemStackU.setStringPersistentData(item, NameSpacedKeys.ITEM_TYPE, "warden_sensor");
                                                        item.setAmount(MyListener.warden_sensorAmount.get(uuid));
                                                        player.getInventory().setItem(i, item);
//                                                        break;

                                                    }
                                                    else {
                                                        playerItem.setAmount(0);// = new ItemStack(Material.AIR);
                                                    }
                                                }
                                            }

                                        }
                                    }
                                    if (!found) {
                                        ItemStack item = new ItemStack(Material.SCULK_SENSOR);
                                        ItemStackU.setStringPersistentData(item, NameSpacedKeys.ITEM_TYPE, "warden_sensor");
                                        item.setAmount(MyListener.warden_sensorAmount.get(uuid));
                                        player.getInventory().addItem(item);
                                    }
                                }
                                //这里二次判断不是bug，是如果增加了一次还没到顶那么继续冷却
                                if (MyListener.warden_sensorAmount.get(uuid) < WardenClass.WARDEN_MAX_SENSOR_COUNT) {
                                    hashMap.put(uuid, WardenClass.WARDEN_SENSOR_COOLDOWN_TICK); //20*25
                                }
                                break;
                            case 217:
                                CaveSpiderClass.caveSpiderFlyby.put(uuid, CaveSpiderClass.CAVE_SPIDER_VENOM_MAX);
                                break;
                        }
                    }
                    else if (index == 0) {  //主动
                        boolean isTF = ClassU.isTransformationMaster(player);
                        if (classEnum == ClassEnum.GHOST_RIDER || isTF) {  //todo 增加tf适配吧 要不然这样好麻烦的
                            GhostRiderClass.ghostRiderVenom.put(uuid, 0);
                            player.removePotionEffect(PotionEffectType.RESISTANCE);
                            if (!GhostRiderClass.ghostRiderHorse_player.containsValue(uuid)) {
                                player.getInventory().setHelmet(ClassItemFactory.ghostRiderPumpkin());
                                GhostRiderClass.ghostRider_activeSkillTaskMap.remove(uuid);
                            }
                            else {
                                //这里在启动融合的时候就已经取消了，所以没必要再取消
                                GhostRiderClass.switchHorse(player, false);
                            }
                        }

                        if (classEnum == ClassEnum.PHOTOGRAPHER) {
                            UUID huskUUID = PhotographerClass.joseph_husk.remove(uuid);
                            if (huskUUID != null) {
                                Skeleton husk = (Skeleton) Bukkit.getEntity(huskUUID);
                                if (husk != null) {
                                    PhotographerClass.PhotographInfo photographInfo = PhotographerClass.husk_photo.remove(husk.getUniqueId());

                                    UUID enemyUUID = photographInfo.getVictimUUID();
                                    PhotographerClass.husk_enemy.remove(huskUUID);
                                    Player enemy = Bukkit.getPlayer(enemyUUID);
                                    if (enemy != null) {
                                        double huskHealth = husk.getHealth();
                                        if (huskHealth < enemy.getHealth()) {
                                            enemy.damage(MyListener.KNOCKBACK_DAMAGE, player);
                                            MyListener.addHealth(enemy, player, (huskHealth - enemy.getHealth()) /2);
                                        }
                                    }
                                    husk.remove();
                                }
                            }
                            ItemStackU.setLeatherArmorColor(player.getInventory().getChestplate(), Color.GRAY);
                            ItemStackU.setLeatherArmorColor(player.getInventory().getLeggings(), Color.GRAY);
                            ItemStackU.setLeatherArmorColor(player.getInventory().getBoots(), Color.GRAY);

//                PassiveSkills.refreshEquipmentPacket(player);
                        }
                        else if (classEnum == ClassEnum.ASSASSIN) {
                            PassiveSkills.refreshEquipmentPacket(player);
                            player.removePotionEffect(PotionEffectType.INVISIBILITY);
                        }
                    }
                    else if (index == 3) {
                    }
                }
            }
            else {
                hashMap.put(uuid, cooldown);
            }
        }
    }

    public static void displayCooldown(Player player) {
        BukkitScheduler scheduler = Bukkit.getScheduler();
        UUID uuid = player.getUniqueId();
        ClassEnum staticClassEnum = ClassEnum.getClassEnumByPlayer(player);
        String p1c = "";//passive skill 1 class prefix
        String p2c = "";
        String a1c = "";//active skill 1 class prefix
        String g1c = "";
        HashSet<HashMap<UUID, Integer>> class_cooldowns = new HashSet<>();
        switch (ScoreboardsAndTeams.getScore(player, "class")) {
            case 5:
                p1c = ChatColor.GRAY + "间隐";
                break;
            case 9:
                p1c = ChatColor.DARK_GRAY + "凋零箭矢";
//                class_cooldowns.add(player_passiveSkill1Cooldown);
                break;
            case 10:
                a1c = ChatColor.WHITE + "引雷";
                break;
            case 12:
                p1c = ChatColor.GOLD + "英勇";
                p2c = ChatColor.GRAY + " 汪汪队";
                break;
            case 13:
                p1c = ChatColor.WHITE + "暴风雪";
                break;
            case 14:
                p1c = ChatColor.GREEN + "地表领域";
                break;
            case 15:
                p2c = ChatColor.BLUE + "魔女之帚";
                break;
            case 18:
                p2c = ChatColor.DARK_RED + "鱿鱼复生";
                break;
            case 30:
                a1c = ChatColor.DARK_AQUA + "音波尖啸";
                p2c = ChatColor.DARK_RED + " 聆听";
                break;
            case 31:
                p1c = ChatColor.WHITE + " 秦始黄芪北极熊";
                a1c = "大招";
                break;
            case 216:
                p2c = ChatColor.DARK_GRAY + "凋零之触";
                break;
            case 217:
                p1c = ChatColor.DARK_PURPLE + "毒液之击";
                p2c = ChatColor.BLUE + " 飞掠";
                break;
            case 306:
                a1c = ChatColor.GOLD + "神圣干预";
                p1c = ChatColor.YELLOW + " 光环";
                p2c = ChatColor.WHITE + " 惩戒";
                g1c = ChatColor.RED + " 慷慨";
                break;
        }

        if (staticClassEnum == ClassEnum.PHOTOGRAPHER) {
            a1c = ChatColor.WHITE + "相中世界";
        }
        else if (staticClassEnum == ClassEnum.BLIGHT) {
            a1c = ChatColor.DARK_GRAY + "枯萎腐败";
        }
        else if (staticClassEnum == ClassEnum.ASSASSIN) {
            a1c = ChatColor.DARK_GRAY + "暗影披风";
            p1c = ChatColor.GRAY + " 暗影步伐";
            p2c = ChatColor.RED + " 大师酿造";
        }
        else if (staticClassEnum == ClassEnum.SHARK)  {
            a1c = ChatColor.DARK_BLUE + "深海来者";
            p1c = ChatColor.RED + " 血怒";
        }
        String finalP1c = p1c;
        String finalP2c = p2c;
        String finalA1c = a1c;
        String finalG1c = g1c;
        BukkitTask task = scheduler.runTaskTimer(MegaWallsClasses.plugin, () -> {
            HashSet<UUID> isHoldingTrackerCompass = org.ajls.trackercompass.MyListener.getIsHoldingTrackerCompass();
//            !isHoldingTrackerCompass.contains(player.getUniqueId())
            if (player.getInventory().getItemInMainHand().getType() != Material.COMPASS) {
                String p11 = "";
                String p21 = "";
                String p22 = "";
                String a11 = "";
                String a12 = "";
                String g11 = "";
                ClassEnum playerClassEnum = ClassEnum.getClassEnumByPlayer(player);
                switch (ScoreboardsAndTeams.getScore(player, "class")) {
                    case 5:
                        ChatColor defaultColor = PassiveSkills.nullInvisibilityMode.getColor(uuid);
                        boolean isDefaultColorForced = false;
                        int mode = PassiveSkills.nullInvisibilityMode.get(uuid);
                        if (mode == 2 || mode == 3) {
                            isDefaultColorForced = true;
                        }
                        p11 = getCooldownTime(player, player_passiveSkill1Cooldown, false, defaultColor,false, isDefaultColorForced)+ChatColor.DARK_GRAY+"/"+ChatColor.AQUA+ n5ll_invisibility.get(player.getUniqueId());
                        break;
                    case 9:
                        p11 = getCooldownTime(player, player_passiveSkill1Cooldown);// passive skill 1 first word
//                        p11 = DARK_GRAY + "凋零箭矢 ";
//                class_cooldowns.add(player_passiveSkill1Cooldown);
                        break;
                    case 10:
                        a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, ChatColor.GREEN, true);// active skill 1 first word
                        break;
                    case 12:
                        p11 = getCooldownAmount(player, PassiveSkills.shaman_heroism, 5);
                        p21 = getCooldownAmount(player, PassiveSkills.shaman_wolfpack, 6);
                        break;
                    case 13:
                        p11 = getCooldownTime(player, player_passiveSkill1Cooldown);
                        break;
                    case 14:
                        p11 = getCooldownAmount(player, PassiveSkills.mole_mineCount);
                        break;
                    case 15:
                        p21 = getCooldownTime(player, player_passiveSkill2Cooldown);
                        break;
                    case 18:
                        p21 = getCooldownTime(player, player_passiveSkill2Cooldown);
                        break;
                    case 30:
                        a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, ChatColor.RED, true);
                        p21 = getCooldownTime(player, player_passiveSkill2Cooldown) + ChatColor.DARK_GRAY+"/"+ChatColor.AQUA+ warden_sensorAmount.get(player.getUniqueId());
                        break;
                    case 31:
                        p11 = getCooldownTime(player, player_passiveSkill1Cooldown);
                        a11 = getCooldownTime(player, player_activeSkill1Cooldown, false, ChatColor.GREEN, false) + ChatColor.DARK_GRAY+"/"+ChatColor.AQUA+ GhostRiderClass.ghostRiderVenom.get(player.getUniqueId());
//                        a12 = getCooldownAmount(player, GhostRiderClass.ghostRiderVenom, GhostRiderClass.GHOST_RIDER_VENOM_MAX, -1);
                        break;
                    case 216:
                        p21 = getCooldownAmount(player, WitherKnightClass.wither_touch);
                        break;
                    case 217:

                        p11 = getCooldownAmount(player, CaveSpiderClass.caveSpiderVenom, CaveSpiderClass.CAVE_SPIDER_VENOM_MAX, -1)
                        + getCooldownTime(player, player_passiveSkill1Cooldown, false, ChatColor.GREEN, false);
                        p21 = getCooldownTime(player, player_passiveSkill2Cooldown, false, ChatColor.GREEN, false);
//                        p22 =
                        if (true || player_passiveSkill2Cooldown.containsKey(player.getUniqueId())) {
                            p21 += ChatColor.DARK_GRAY+"/"+ChatColor.AQUA+ CaveSpiderClass.caveSpiderFlyby.get(player.getUniqueId());
                        }
                        break;
                    case 306:
                        if (AngelClass.divineInterventionActivated.containsKey(uuid)) {
                            //搏命挣扎关天大事优先显示
                            a11 = getCooldownTime(player, AngelClass.divineInterventionActivated, true, ChatColor.DARK_RED, false, false);
                        }
                        else {


                            if (Cooldown.player_activeSkill1Cooldown.containsKey(uuid)) {
                                //开启大招不显示干预冷却，通过颜色区分
                                if (AngelClass.divineInterventionCooldown.containsKey(uuid)) {
                                    defaultColor = ChatColor.GOLD;
                                }
                                else {
                                    defaultColor = ChatColor.GREEN;
                                }
                                a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, defaultColor, false, false);
                            }
                            else {
                                a11 = getCooldownTime(player, AngelClass.divineInterventionCooldown, true, ChatColor.RED, true, false);
                            }
                        }


                        p11 = getCooldownTime(player, player_passiveSkill1Cooldown);
                        if (player_passiveSkill2Cooldown.containsKey(uuid)) {
                            p21 = getCooldownTime(player, player_passiveSkill2Cooldown);
                        }
                        else {
                            p21 = getAngelDisciplineAmount(player);
                        }


                        g11 = getCooldownAmount(player, AngelClass.generous);

                        break;
                }

                if (playerClassEnum == ClassEnum.PHOTOGRAPHER) {
                    a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, ChatColor.GREEN, true, false);
                }
                else if (playerClassEnum == ClassEnum.BLIGHT) {
                    a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, ChatColor.RED, true, false);
                }
                else if (playerClassEnum == ClassEnum.ASSASSIN) {
                    a11 = getCooldownTime(player, player_activeSkill1Cooldown, true, ChatColor.GREEN, true, false);
                    p11 = getCooldownTime(player, player_passiveSkill1Cooldown, true, ChatColor.RED, false, false);
                    if (player_passiveSkill2Cooldown.containsKey(uuid)) {
                        p21 = getCooldownTime(player, player_passiveSkill2Cooldown, true, ChatColor.RED, false, false);
                    }
                    else {
                        double damage = AssassinClass.master_brewing_damage.getOrDefault(uuid, 0d);
                        ChatColor defaultColor = ChatColor.RED;
                        if (damage >= 3) {
                            defaultColor = ChatColor.YELLOW;
                        }
                        if (damage >= 5) {
                            defaultColor = ChatColor.GREEN;
                        }
                        DecimalFormat format = new DecimalFormat("0.#");

                        String damageString = format.format(damage);
                        p21 =   " " + defaultColor + damageString + ChatColor.DARK_GRAY + "/" + ChatColor.GREEN + "6";
                    }

                }
                else if (playerClassEnum == ClassEnum.SHARK) {
                    a11 = getCooldownTime(player, ClassEnum.SHARK, CooldownType.ACTIVE_1);
                    p11 = getCooldownAmount(player, SharkClass.bloodRageCount, 4, -1);
                }

                //todo 用list来存储这些吧，这样也好分辨什么时候需要空格，未设置的c就跳过，相邻两个自动加空格
                String finalString = finalA1c + a11 + a12 + finalP1c + p11 + finalP2c + p21 + p22 + finalG1c + g11;
                if (!finalString.isEmpty()) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacy(finalString));  //修复了基岩版玩家显示空actionbar的bug
                }

            }
        },0 , 1);
        player_cooldownTask.put(uuid, task);
    }

    public static void notDisplayCooldown(Player player) {
        UUID playerUUID = player.getUniqueId();
        player_cooldownTask.remove(playerUUID);
    }

    public static void disableDisplayCooldown(Player player) {
        BukkitTask task = player_cooldownTask.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }


    public static String getCooldownTime(Player player, int cooldown, boolean tick_or_cross, ChatColor defaultColor, boolean isActive, boolean isDefaultColorForced) {
        String p1n;
        if (isActive) {
            tick_or_cross = EnergyAccumulate.canActivateSkill(player);
        }
        if (tick_or_cross) {  //对应死灵这种冷却好了才能用的，所以默认是tick，但是也有黑军这种需要客制化的
            p1n = ChatColor.GREEN + " ✔";
        }
        else {
            p1n = ChatColor.RED + " ✘";
        }
//        String
        if (cooldown != 0) {
            double cooldownShow = ((double) cooldown / 20);
            if (cooldownShow >= 1) {
                cooldownShow = (int) Math.ceil(cooldownShow);
                DecimalFormat format = new DecimalFormat("0.#");
                p1n = " " + defaultColor + format.format(cooldownShow) + "s";  //当有冷却时的默认颜色，一般是RED，比如死灵表示冷却没好不能用，但是也有溺尸王这种只有在冷却中才有用的职业
            }
            else {
                cooldownShow = (Math.ceil(cooldownShow * 10) / 10);
                ChatColor lowTimeColor = ChatColor.YELLOW;
                if (isDefaultColorForced) {
                    lowTimeColor = defaultColor;
                }
                p1n = " " + lowTimeColor + cooldownShow + "s";
            }
        }
        return p1n;

    }
    //todo 改更customize一点，比如传入default color 和lowtimcolor，如果都传一样的就是Forced
    //forced就是是否要覆盖和lowtimcolor的黄色
    public static String getCooldownTime(Player player, HashMap<UUID, Integer> player_cooldown, boolean tick_or_cross, ChatColor defaultColor, boolean isActive, boolean isDefaultColorForced) {
        UUID uuid = player.getUniqueId();
        int cooldown = 0;
        if (player_cooldown.containsKey(uuid)) {
            cooldown = player_cooldown.get(uuid);
        }
        return getCooldownTime(player, cooldown, tick_or_cross, defaultColor, isActive, isDefaultColorForced);
    }


    public static String getCooldownTime(Player player, ClassEnum classEnum, CooldownType cooldownType) {
        HashMap<UUID, Integer> cooldownMap = getCooldownMap(cooldownType);
        return getCooldownTime(player, cooldownMap);
    }
    public static String getCooldownTime(Player player, HashMap<UUID, Integer> player_cooldown) {
        return getCooldownTime(player, player_cooldown, true, ChatColor.RED, false);
    }

    public static String getCooldownTime(Player player, HashMap<UUID, Integer> player_cooldown, boolean tick_or_cross, ChatColor defaultColor, boolean isActive) {
        return getCooldownTime(player, player_cooldown, tick_or_cross, defaultColor, isActive, false);
    }


    public static String getCooldownTime(Player player, TimestampMap<UUID> timestampMap, boolean tick_or_cross, ChatColor defaultColor, boolean isActive, boolean isDefaultColorForced) {
        int cooldown = 0;
        UUID uuid = player.getUniqueId();
        if (timestampMap.containsKey(uuid)) {
            cooldown = timestampMap.getTimestamp(uuid) - Bukkit.getCurrentTick();
        }
        return getCooldownTime(player, cooldown, tick_or_cross, defaultColor, isActive, isDefaultColorForced);
    }


//    public static String getCooldownAmount(double amount, int cap) {
//
//    }
    public static String getCooldownAmount(int cooldown, int cap, int ready) {
        String p1n = ChatColor.GREEN + " ✔";
        if (cooldown != ready) {
            p1n = " " + ChatColor.GRAY + String.valueOf(cooldown) + ChatColor.DARK_GRAY + "/" + ChatColor.GREEN + cap;
        }
        return p1n;
    }

    public static String getCooldownAmount(Player player, HashMap<UUID, Integer> player_cooldown, int cap, int ready) {
        UUID uuid = player.getUniqueId();

        int amount = 0;
        if (player_cooldown.containsKey(uuid)) {
            amount = player_cooldown.get(uuid);
        }
        return getCooldownAmount(amount, cap, ready);
    }
    public static String getCooldownAmount(Player player, HashMap<UUID, Integer> player_cooldown, int cap) {
        return getCooldownAmount(player, player_cooldown, cap, cap-1);
    }


    public static String getCooldownAmount(Player player, HashMapInteger<UUID> player_cooldown) {
        return getCooldownAmount(player, player_cooldown, player_cooldown.getUpperBound() + 1);
    }

    public static String getAngelDisciplineAmount(Player player) {
        UUID playerUUID = player.getUniqueId();
        if (!AngelClass.disciplineInfoHashMap.containsKey(playerUUID)) {
            return getCooldownAmount(0, 4, 3);
        }
        else {
            return getCooldownAmount(AngelClass.disciplineInfoHashMap.get(playerUUID).getTimes(), 4, 3);
        }

    }



}
