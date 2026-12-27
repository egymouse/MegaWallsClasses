package org.ajls.megawallsclasses;

import com.destroystokyo.paper.ParticleBuilder;
import org.ajls.cactusgenerator.cosmetics.Bloody;
import org.ajls.lib.utils.ScoreboardU;
import org.ajls.megawallsclasses.classsystem.ClassConfigManager;
import org.ajls.megawallsclasses.commands.*;
import org.ajls.megawallsclasses.customclasses.*;
import org.ajls.megawallsclasses.custommusic.MidiMusicPlayer;
import org.ajls.megawallsclasses.listeners.DisableOffHandListener;
import org.ajls.megawallsclasses.listeners.ImpalingListener;
import org.ajls.megawallsclasses.listeners.InventoryListener;
import org.ajls.megawallsclasses.listeners.PlayerDropItemListener;
import org.ajls.megawallsclasses.listeners.spawnprotection.SpawnProtectionListener;
import org.ajls.megawallsclasses.packetlisteners.PacketListener;
import org.ajls.megawallsclasses.packetlisteners.PacketListenerNew;
import org.ajls.megawallsclasses.playerdata.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scoreboard.*;

import javax.sound.midi.InvalidMidiDataException;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

import static org.ajls.megawallsclasses.ActiveSkills.block_moleBlockState;
//import static org.ajls.megawallsclasses.PassiveSkills.nullPassiveSkillDisable;
import static org.ajls.megawallsclasses.GameManager.wither_team;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.*;
import static org.ajls.trackercompass.MyListener.setTracked_teams;

public final class MegaWallsClasses extends JavaPlugin {
    public static MegaWallsClasses plugin;
    public static boolean speedMode = true;

    public static MidiMusicPlayer getMidiMusicPlayer() {
        return midiMusicPlayer;
    }

    public static MidiMusicPlayer midiMusicPlayer;
//    public static TractorCompass tractorCompass = new TractorCompass();

    public static MegaWallsClasses getPlugin() {
        return plugin;
    }



//    public static int time = 0;
    /*
    取消玩家自己射自己加能量
    黑君隐身被攻击显示提示//message and color 冷却变金色
    黑军隐身换职业没了
    力量双倍伤害包括了力量原本的伤害加成
     */

    //TODO white team can shoot himself to get energy, spider fall damage will kill himself, spider explosion will kill the other, 303 bow hit will kill the other, class description add missing, class name to normal
    //todo 服务器清爽化结构化 插件烦人的都重写，cacutils也写好来 比如scp330 railgun water attribute中depend的麻烦 还有Protocolib的区块数据
    //todo 配置文件先玩家再数据，这样一读就读玩家所有数据，直接加载到内存
    //todo 加入dummy player防止玩家退出游戏像ec一样暴毙，就和afk的玩家一样
    //todo 加入格挡，副手变成盾
    //todo 玩家只有未在无敌帧时被打加能量（比如僵尸被打加能量只能加一次，其他职业打别人只有第一个打的才能加）
    //todo 箭矢打到队友可以穿过去
    //todo purpur搞一个尝试attack的事件，这样可以监听尝试攻击来修改伤害，而不用被原版的this.isInvulnerableTo(damagesource)什么的束缚
    //todo 同一队伍强dis friendly  fire
    //todo tf修复 d服没有盔甲韧性  职业重写数值 复活到树上 骷髅白队射箭打自己 骷髅爆炸箭打别人給生命回复 复活到树叶里面
    //todo 取消掉前冲攻击的音效
    //todo playerdata npr解决
    //todo d服龙
    //todo 更改头顶显示名称 ClientboundPlayerInfoUpdatePacket ClientboundSetPlayerTeamPacket
    //todo 修复幻变大师切换职业物品 背包不够的bug
    // midi支持are you lost这种更多音色 映射到我的世界原版音色


    //todo 增加传奇11连杀 增加tab显示血量 ***
    //todo 复活的时候慢慢显示整个人 让敌人有预备
    //todo itemkind implement .. 用对应代码 https://chat.deepseek.com/a/chat/s/0c233cbe-2773-4952-93b4-fba03d532cf4 加入布吉岛对应职业
    // 关闭物品栏自动保存 增加一个取消保存按钮
    // 龙伤害范围 解决了
    // 龙剑研究    解决了
    // 龙攻击获取能量 解决了
    // 方块太少了 ***
    // 雪人数量限制
    // 水果三叉戟 解决了
    // EXFL0SIONDisable Attack Cooldoun发现不是ENTITT_ATTACK
    //todo 切换职业时造成的冷却和职业清单暂存，比如warden靠冷却回复sensor 但是如果换了其他职业冷却好了不会恢复sensor，而且我插件是给予调用来互相递进的，一个断全断
    // 萨满虚弱0.5hp 学习基岩版java版低版本高版本区别 然后加入不同职业适配不同版本机制
    // 龙地狱火导致自动能量累计出bug 也不知道如何稳定复现
    // java.lang.NullPointerException: null
    // 老鼠挖砂土
    // override enable/disable class
    //todo 除了神秘的踩人减少毒液之击（明明有小于0.1伤害 return)和毒液之击中增伤外其他都做好了
    // 还有洞穴蜘蛛水平跳更远，竖直跳比较低手感才好
    // 自定义物品栏顺序增加选择d服普通/传奇职业选项
    //todo 其他插件整合一下，对原版逻辑的修改直接改服务端更好
    //todo 研究bukkitTask底层和时序 自己实现会不会更方便 如果创建多个bukkitTask会不会内存爆炸 bukkit是否维护一个优先队列管理最先要执行的task
    // 指南针因为setClassItem用不了了
    // myListener次序问题 蜘蛛踩人也算能量累积
    // purpur击退直接改，伤害计算直接改 要不然*1.2就不行
    // geyser解决
    // blocksmanager学习思路 看能增加什么好用的东西
    // todo 猪排减少秒切会出bug，血药替换一样(因为1tick延迟的原因)
    // todo 搞定geyser
    //      试试packetevents和packetWrapper
    // todo 增加基于插件的队伍系统 更改玩家显示名称增加传奇标和职业  至少玩家不能打自己（比如射箭）（监听damage然后取消射箭的)，把职业Listener逻辑挪到对应的职业类里面



    //todo 玩家interact block回导致主动触发两次 那么雪人，或者后面天赋无限火力就不行

    //protocollib的todo 设置糖果世界 石头是粉色混凝土，铁是白 煤炭是褐 幻变大师正常隐藏手中物品
    //todo 重置物品栏也会导致物品栏被保存 通过调换重置和打开物品栏的顺序看能不能解决
    // 自定义kb貌似弓箭也会触发，毕竟sprintingEnable disable会显示，但是不知道为什么event.getCause() != io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK)判断的debug没显示



    //todo 下马没有冷却 activeskill忘记触发统一路径 导致幻变出bug 灵魂沙没有凋零 cooldown上马也会触发 监守者cd砍 不是15s 龙弓左键
    //todo 龙火 ghostRider火 一直伤害 还有凋零一直不造成伤害 加上雕刻南瓜伪装 ghostRider方块优先级怎么搞 还有和不同职业的 马更改外观
    //todo 剑扔出去 ghostRider持续灵魂沙 addHealth注册玩家攻击 POtionEffect架构研究
    //todo ghostRider融合后如果马没了 不会触发灵魂沙
    //todo 监守者聆听到人会显示信息， 对应的人也会显示 行踪暴露 然后只有不发光了再被聆听才会继续触发 需要可更新的优先队列（一个绑定hashmap，之后获取二叉堆的地址更新）

    //todo ## 解决方案
    //todo 恶灵骑士马增加step 2 blocks height
    //todo 我的世界mcp研究跳跃和速度包的覆盖特点
    //todo 洞穴蜘蛛如果超过一段时间没用毒液之击就取消
    //todo 幻变大师切换职业导致恶灵骑士的大招一直不消失
    //todo 重写原版potion,使得职业自定义效果可以随时移除而不影响原版 想一想数据结构
    //todo 洞穴蜘蛛跳跃继续测试
    //todo 研究基岩版和java版区别 然后魔改服务端 可能要考虑升级服务端到最新版了
    //todo 把冷却分成每个职业独立冷却
    //todo 为什么setHealth不会触发客户端生命值闪烁（entityRegainHealth)而正常自然回血可以
    //todo 九天揽月修复  凋零头伤害修复 研究基岩版爆炸伤害区别
    //todo 加入无敌帧只收到第一个能量
    //todo 职业剑不能q扔出，但是能正常掉落，别人捡起后可以按q扔出（说白了就是普通剑，但是保留了职业剑防扔的效果，当然最好保留职业剑右键激活技能，就算别人捡起也是一样 应该可以通过新家一个pdc叫droppable(q)和deathDroppable(玩家死亡），setClassSword默认设置成false，但是掉下来后就移除pdc就行
    //todo 特制力量 用基岩版逻辑 发给客户端包一样
    //todo 三叉戟忠诚背包满时间
    //todo 低版本服务器速度逻辑(有时候0.9 有时候0.8 而且受到travel衰减)
    //todo 冷却tick包不包括20
    //todo 修复潜行刺客虚弱太大无法造成伤害
    //todo 秒切导致药吞剑
    //todo 鼹鼠太扎啤了 给铁剑
    //todo 加入fk
    //todo 凋零骑士卡崩
    //todo 骷髅王重写
    //todo 默认java新版本力量，加入java老版本力量，基岩版力量，然后还有特殊增伤的增伤力量（就是可以自定义增伤比例），直接做到java老力量里面，这样就能适配秒掉了，还要和插件适配（比如蜘蛛打完4刀力量没了，这时候要手动清理）
    //todo 基岩版附魔逻辑给超能力职业战争和jojo职业
    //todo 高版本伤害逻辑给布吉岛职业战争
    //todo hook ClientboundSetEquipmentPacket 来call event
    //todo 基岩版力量
    //
    //### 方案 A：只是不想看到警告（推荐，离线服）
    //
    //关闭服务端的皮肤异步拉取：
    //Purpur 配置 `purpur.yml`
    //
    //```
    //settings:
    //  fetch-profiles: false
    //```
    //
    //重启服务端，就不会再去请求 Mojang API，这条警告消失，缺点：玩家无法加载正版皮肤。
    // [23:54:27 WARN]: Couldn't look up profile properties for 1d7bdb9b-f332-38a4-8d7d-89298a2b6b4b
    //com.mojang.authlib.exceptions.MinecraftClientException: Failed to read value <!DOCTYPE html PUBLIC '-//W3C//DTD XHTML 1.0 Transitional//EN' 'http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd'>
    //<html xmlns='http://www.w3.org/1999/xhtml'>
    //
    //<head>

    private Path datapackPath;
    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        midiMusicPlayer = new MidiMusicPlayer(MegaWallsClasses.getPlugin());
        saveDefaultConfig();  //如果没有config.yml，把默认的拉过来
        getConfig().options().copyDefaults(true);
        //这行代码设置了一个“开关// ”（copyDefaults），告诉Bukkit的配置API：当从getConfig()读取一个不存在的配置项时，自动用插件JAR里config.yml的预设值去填充。
        //todo 我不知道，反正新增职业名称这段代码时实测根本没有copyDefaults，这怎么办（）
        saveConfig(); //保存到磁盘
//
//        // 1. 将 jar 内的 datapack 资源解压到插件数据目录
//        try {
//            datapackPath = getDataFolder().toPath().resolve("bedrock_impaling");
//            extractResourceFolder("/datapack", datapackPath);
//        } catch (IOException e) {
//            getLogger().severe("数据包解压失败: " + e.getMessage());
//        }

//        getConfig().set("test", new ItemCount(ItemKind.ARROW, 12));
//        saveConfig();
//        ItemCount itemCount = (ItemCount) getConfig().get("test", ItemCount.class);
//        Bukkit.broadcastMessage(itemCount.toString());



        Bloody.registerPlayerDeathItems(CustomEventsOld.getPlayer_deathItems());
        ClassConfigManager.getInstance(this);  //其实也不用写，反正调用时会自动传入instance


        PluginManager pluginManager = getServer().getPluginManager();
        MyListener myListener = new  MyListener();
        getServer().getPluginManager().registerEvents(myListener, this);
        getServer().getPluginManager().registerEvents(new InventoryListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerDropItemListener(), this);
        pluginManager.registerEvents(new DisableOffHandListener(), this);
        pluginManager.registerEvents(new ImpalingListener(), this);

        new SpawnProtectionListener();

        getCommand("class").setExecutor(new ChangeClass());
        getCommand("blue").setExecutor(new Blue());
        getCommand("red").setExecutor(new Red());
        getCommand("start").setExecutor(new Start());
        getCommand("order").setExecutor(new Order());
        getCommand("backdoor").setExecutor(new Backdoor());
        getCommand("test").setExecutor(new Test());
        getCommand("l").setExecutor(new L());
        getCommand("energetic").setExecutor(new Energetic());
        getCommand("ec").setExecutor(new ECCommand());

//        PacketListener.registerPacketListener();
        PacketListenerNew.registerPacketListener();
        //todo 把protocollib修复一下

        World world = getServer().getWorld("world");
        Configuration configuration = getConfig();
        Location mapMinLoc = new Location(world, configuration.getInt("locations.loc_map_min.x"), configuration.getInt("locations.loc_map_min.y"), configuration.getInt("locations.loc_map_min.z"));
        Location mapMaxLoc = new Location(world, configuration.getInt("locations.loc_map_max.x"), configuration.getInt("locations.loc_map_max.y"), configuration.getInt("locations.loc_map_max.z"));
//        forceloadMap(mapMinLoc, mapMaxLoc);
        world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        world.setGameRule(GameRule.DO_MOB_LOOT, false);
//        world.setGameRule(GameRule.KEEP_INVENTORY, true);
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        world.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);
        world.setGameRule(GameRule.NATURAL_REGENERATION, true);
        world.setGameRule(GameRule.RANDOM_TICK_SPEED, 0);
//        world.setGameRule(GameRule.MOB_GRIEFING, true); //保证爆炸能破坏方块
        world.setGameRule(GameRule.FIRE_DAMAGE, true);  //防止神秘地图取消这俩
        world.setGameRule(GameRule.FALL_DAMAGE, true);
        world.setGameRule(GameRule.DROWNING_DAMAGE, true);
//        world.setGameRule(GameRule.SPAWN_CHUNK_RADIUS,  0);


        //newgamerule below
//        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        world.setDifficulty(Difficulty.EASY);
        registerTeam("blue_team");
        registerTeam("red_team");
        registerTeam("yellow_team");
        registerTeam("green_team");
        setTeamRule("blue_team", Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        setTeamRule("red_team", Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        setTeamRule("yellow_team",  Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        setTeamRule("green_team", Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
        setFriendlyFire("blue_team", false);
        setFriendlyFire("red_team", false);
        setFriendlyFire("yellow_team", false);
        setFriendlyFire("green_team", false);
        setTeamColor("blue_team", ChatColor.BLUE);
        setTeamColor("red_team", ChatColor.RED);
        setTeamColor("yellow_team", ChatColor.YELLOW);
        setTeamColor("green_team", ChatColor.GREEN);
        ArrayList<String> tracked_teams = new ArrayList<>();
        tracked_teams.add("blue_team");
        tracked_teams.add("red_team");
        tracked_teams.add("yellow_team");
        tracked_teams.add("green_team");
        setTracked_teams(tracked_teams);
        //视觉辨识度最高：推荐 红、蓝、黄、绿。这样相邻颜色对比更强，且尽量避免红绿相邻，对色弱人群更友好。



        ScoreboardU.createScoreboard("class");
        ScoreboardU.createScoreboard("energy");
        if (ScoreboardU.getObjective("showhealth") == null) {
            ScoreboardU.createScoreboard("showhealth", "health");
            ScoreboardU.setDisplaySlot("showhealth", DisplaySlot.BELOW_NAME);
            ScoreboardU.setDisplayName("showhealth", ChatColor.RED + "❤");
        }
        if (ScoreboardU.getObjective("showhealthtab") == null) {
            ScoreboardU.createScoreboard("showhealthtab", "health");
            ScoreboardU.setDisplaySlot("showhealthtab", DisplaySlot.PLAYER_LIST);
            ScoreboardU.setDisplayName("showhealthtab", ChatColor.RED + "❤");
        }
        Objective killsObjective = ScoreboardU.createScoreboard("kills");
        killsObjective.setDisplaySlot(DisplaySlot.SIDEBAR);

        Objective finalKillsObjective = ScoreboardU.createScoreboard("final_kills");
        finalKillsObjective.setDisplaySlot(DisplaySlot.SIDEBAR);

        ScoreboardU.createScoreboard("tf"); //transformation master  //todo 搞好tf自定义物品的替换，别吞其他物品，或者依靠物品metadata区分，导致物品无法合并 (直接别补发补给性物品，比如方块和食物和弓箭）

        if (world.getBlockAt(0, 38, 0).getType() == Material.RED_TERRACOTTA) {
            CrazyWallsManager.fillAir();
        }


//        PassiveSkills.elaina_icicleSpinTask();

//        BukkitScheduler scheduler = plugin.getServer().getScheduler();
//        scheduler.scheduleSyncRepeatingTask(plugin, () -> {
//            // Do something
//        }, 0L, 1L);
//        Cooldown.playerCooldowns.add(Cooldown.player_passiveSkill1Cooldown);
//        Cooldown.playerCooldowns.add(Cooldown.player_passiveSkill2Cooldown);
        Cooldown.registerCooldowns();
//        HashSet<HashMap<UUID, Integer>> playerCooldownsClone = (HashSet<HashMap<UUID, Integer>>) Cooldown.playerCooldowns.clone();
        BukkitScheduler scheduler = plugin.getServer().getScheduler();
//        Cooldown.registerCooldowns();
        scheduler.runTaskTimer(plugin, () -> {



//            for (Player player : Bukkit.getOnlinePlayers()) {
//                Location loc = player.getLocation();
//                World world1 = player.getWorld();
//                int minX = loc.getBlockX() - 15;
//                int minY = loc.getBlockY() - 15;
//                int minZ = loc.getBlockZ() - 15;
//                int maxX = loc.getBlockX() + 15;
//                int maxY = loc.getBlockY() + 15;
//                int maxZ = loc.getBlockZ() + 15;
//                for (int x = minX; x <= maxX; x++) {
//                    for (int y = minY; y <= maxY; y++) {
//                        for (int z = minZ; z <= maxZ; z++) {
//                            if (y < 21)continue;
//                            Block block = world1.getBlockAt(x, y, z);
//                            if (block.getType() == Material.RED_TERRACOTTA
//                                    ||  block.getType() == Material.LIME_TERRACOTTA
//                            || block.getType() == Material.RED_STAINED_GLASS
//                            || block.getType() == Material.LIME_STAINED_GLASS) {
//                                block.setType(Material.AIR);
//                            }
//                        }
//                    }
//                }
//            }
            int currentTick = Bukkit.getCurrentTick();
//            time++;
            PassiveSkills.baseDegree++;
            if (PassiveSkills.baseDegree >= 360) {
                PassiveSkills.baseDegree = 0;
            }
            for (int i = 0; i < Cooldown.playerCooldowns.size(); i++) {
                HashMap<UUID, Integer> cooldown = Cooldown.playerCooldowns.get(i);
                Cooldown.removeCooldown(cooldown, 1, i);
            }
            PlayerDataManager.tick();
//            ImmobilizationGeneClass.immobilizedPlayers_timestamp.tick();


//            WitherKnightClass.witherTouchVictim_wkt_timestampMap.forEachEntry( (UUID victimUUID, Map.Entry<UUID, WitherKnightClass.WitherTouchInfoNode> entry) -> {
//                UUID wktUUID = entry.getKey();
//                if (entry.getValue().getTimestamp() <= currentTick) {
//                    entry.getValue().run();
//                }
//            });  //todo 乱写的 cocurrent modification exception很正常
//



            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID playerUUID = player.getUniqueId();
                ClassEnum classEnumPlayer = ClassEnum.getClassEnumByPlayer(player);
                ItemStack itemStackInMainHand = player.getInventory().getItemInMainHand();
                ItemStack helmet = player.getInventory().getHelmet();
                ItemStack chestplate = player.getInventory().getChestplate();
                ItemStack leggings = player.getInventory().getLeggings();
                ItemStack boots = player.getInventory().getBoots();
                for (ClassEnum classEnumEnchantment : ClassEnum.values()) {
                    if (classEnumEnchantment.classId > 2000) {
                        boolean containsClassEnchantment = ClassEnum.hasClassEnchantment(itemStackInMainHand, classEnumEnchantment)
                                || ClassEnum.hasClassEnchantment(helmet, classEnumEnchantment)
                                || ClassEnum.hasClassEnchantment(chestplate, classEnumEnchantment)
                                || ClassEnum.hasClassEnchantment(leggings, classEnumEnchantment)
                                || ClassEnum.hasClassEnchantment(boots, classEnumEnchantment);


                        boolean hasClassEnchantmentLenientOrIsClass = ClassEnum.hasClassEnchantmentLenientOrIsClass(player, classEnumEnchantment);
                        boolean isClassOrTF = ClassEnum.isClassOrTF(player, classEnumEnchantment);
                        if (containsClassEnchantment) {
                            //根据classEnum匹配逻辑好吧
                            if (classEnumEnchantment == ClassEnum.WITHER_GUARDIAN) {
                                if (Bukkit.getCurrentTick() % 20 == 0) {
                                    WitherSkull witherSkull = player.launchProjectile(WitherSkull.class, player.getLocation().getDirection().multiply(0.1));
                                }
                            }
                            else if (classEnumEnchantment == ClassEnum.REPEATING_CROSSBOW) {
                                if (currentTick % 2 == 0) {
//                                    Arrow arrow =  player.launchProjectile(Arrow.class, player.getLocation().getDirection().multiply(1));
//                                    arrow.setGravity(false);


                                    Arrow arrow = (Arrow) world.spawnEntity(player.getEyeLocation(), EntityType.ARROW);
                                    arrow.setVelocity(player.getLocation().getDirection().multiply(2));
                                    arrow.setShooter(player);
                                    arrow.setGravity(false);
//                                    scheduler.runTaskLater(getPlugin(), () -> {
//                                        arrow.setNoPhysics(true);
//                                    }, 0);
                                }
                            }
                            else if (classEnumEnchantment == ClassEnum.IMMORTAL_REDEMPTION) {
                                if (currentTick % ImmortalRedemptionClass.TOTEM_REFRESH_CD == 0) {
                                    if (player.getInventory().getItemInOffHand().getType() == Material.AIR) {
                                        player.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));
                                    }
                                }
                            }
                            else if (classEnumEnchantment == ClassEnum.POTION_MASTER) {
                                if (currentTick % 200 == 0) {
                                    PotionMasterClass.applyPotionEffect(player, true);
                                }
                            }

                        }

                        //todo 可以优化  先通过method 如果是直接直接返回1的array，如果是tf直接返回3的array(遍历附魔得到)，然后遍历array甩给下面的
                        //todo 真正麻烦的是多态，如果直接classEnum.activate，那么在获取的时候就需要动态调整 还要区分是老职业还是新职业决定是否add
                        if (isClassOrTF) {
                            if (classEnumEnchantment == ClassEnum.BOMBING_MANIAC) {
                                if (currentTick % 100 == 0) {  //实际逻辑大概是10秒自动累积，如果5秒内用过雪球那么5秒后会给一个雪球，当然5s内多次使用也是只给一个
                                    player.getInventory().addItem(BombingManiacClass.explosiveSnowball(1));
                                }
                            }
                        }



                        if (hasClassEnchantmentLenientOrIsClass) {
                            if (classEnumEnchantment == ClassEnum.SKY_MESSENGER) {
                                ArrayList<Player> players = MyListener.getNearbyPlayers(player, 4, 114514);
                                for (Player otherPlayer : players) {
                                    otherPlayer.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 40, 2));
                                }
                            }
                        }

                    }
                }







                Location location = player.getLocation().add(0, -0.1, 0);
                Location blockLocation = location.toBlockLocation();
                blockLocation.setYaw(0);
                blockLocation.setPitch(0);
                GhostRiderClass.GhostRiderBlockData  ghostRiderBlockData = GhostRiderClass.location_GhostRiderBlockData.get(blockLocation);
                if (ghostRiderBlockData != null) {
                    ghostRiderBlockData.apply(player);
                }


                if (classEnumPlayer == ClassEnum.SKELETON_LORD) {
                    ArrayList<Player> players = MyListener.getNearbyPlayers(player, 114514, 1);
                    if (players != null && players.size() > 0) {
                        MyListener.skeleton_lord_player.put(player.getUniqueId(), players.get(0).getUniqueId());
                    }


                    if (MyListener.skeleton_general_skeleton_lord.containsValue(player.getUniqueId())) {
                        if (Bukkit.getCurrentTick() % 100 == 0) {
//                            MyListener.addHealth(player, -1.5);
                        }
                    }

                }
                else if (classEnumPlayer == ClassEnum.STEALTH_ASSASSIN) {
                    if (currentTick % 40 == 0) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20, 0, false, false));
                    }
                }


//                double health = player.getHealth();
//                // 使用 Adventure Component (Paper 推荐)
//                Component name = Component.text(player.getName())
//                        .append(Component.text(" ❤" + (int) Math.ceil(health))
//                                .color(NamedTextColor.RED));
//                player.playerListName(name); // Paper API
//                // Spigot 旧版: player.setPlayerListName(player.getName() + " ❤" + (int) health);
//                //todo https://chat.deepseek.com/share/zfkbomtln58ds9q5al
//                //https://chat.deepseek.com/a/chat/s/49d20b5c-c9ea-4a5b-a5ba-bcc2cf2ad35d


                ////todo加上player health change event
                if (WitherKnightClass.witherTouchVictim_wkt_task.containsKey(playerUUID)) {
                    if (player.getHealth() < player.getMaxHealth()*0.2) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, -1, 0, false, false));
                    }
                    else {
                        player.removePotionEffect(PotionEffectType.GLOWING);
                    }
                }



            }
            //onlinePlayerIteratorEnd
            for (UUID tridentUUID : GravitationalTurbulenceClass.holeTridents) {
                Trident trident = (Trident) Bukkit.getEntity(tridentUUID);
                if (trident != null) {
                    Player player = (Player) trident.getShooter();
                    UUID playerUUID = player.getUniqueId();
                    //execute @e[tag=hole] ~ ~ ~ particle minecraft:colored_flame_particle ~ ~ ~
                    Location location = trident.getLocation();
                    new ParticleBuilder(Particle.FLAME)
                            .location(location)
                            .count(5) // 粒子数量
                            .offset(0.2, 0.2, 0.2) // 扩散范围
//                            .data(Color.fromRGB(255, 100, 111)) // 尝试设置橙色，部分版本可能无效
                            .speed(0)
                            .spawn();

//                    execute @e[tag=hole] ~ ~ ~ tp @e[scores={job=!37},type=!thrown_trident,r=4] @s
                    for (Entity entity : trident.getNearbyEntities(4, 4, 4)) {
                        if (entity != trident && entity.getUniqueId() != playerUUID) {
                            entity.teleport(location);
                        }
                    }

                }

            }
            Iterator<Map.Entry<Location, GhostRiderClass.GhostRiderBlockData>> it =
                    GhostRiderClass.location_GhostRiderBlockData.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Location, GhostRiderClass.GhostRiderBlockData> entry = it.next();
                Location location = entry.getKey();
                GhostRiderClass.GhostRiderBlockData blockData = entry.getValue();
                boolean canRemove = blockData.tick();
                if (canRemove) {
                    it.remove();
                }
            }
        }, 1, 1);
//        BlocksModify.fill(configuration.getInt("locations.loc_map_min.x"), configuration.getInt("locations.loc_map_min.y"), configuration.getInt("locations.loc_map_min.z"), configuration.getInt("locations.loc_map_max.x"), configuration.getInt("locations.loc_map_max.y"), configuration.getInt("locations.loc_map_max.z"));configuration.getInt("locations.loc_map_min.x"), configuration.getInt("locations.loc_map_min.y"), configuration.getInt("locations.loc_map_min.z"), configuration.getInt("locations.loc_map_max.x"), configuration.getInt("locations.loc_map_max.y"), configuration.getInt("locations.loc_map_max.z")
        BlocksModify.setBiome(configuration.getInt("locations.loc_map_min.x"), configuration.getInt("locations.loc_map_min.y"), configuration.getInt("locations.loc_map_min.z"), configuration.getInt("locations.loc_map_max.x"), configuration.getInt("locations.loc_map_max.y"), configuration.getInt("locations.loc_map_max.z"), Biome.SNOWY_PLAINS);


        for (ClassEnum ce : ClassEnum.values()) {
            ce.customClass.initializeCommonItems();  //等enum全部初始化后再执行
        }



        for (Player player : getServer().getOnlinePlayers()) {
            try {
                myListener.onPlayerJoin(new PlayerJoinEvent(player, "插件重载的伪加入游戏"));
            } catch (InvalidMidiDataException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

//    // 工具方法：将 jar 内的资源目录复制到外部路径
//    private void extractResourceFolder(String resourcePath, Path targetPath) throws IOException {
//        if (!Files.exists(targetPath)) {
//            Files.createDirectories(targetPath);
//        }
//
//        try (FileSystem fs = FileSystems.newFileSystem(getClass().getResource(resourcePath).toURI(), this.getClass().getClassLoader())) {
//            Path sourcePath = fs.getPath(resourcePath);
//            Files.walkFileTree(sourcePath, new SimpleFileVisitor<Path>() {
//                @Override
//                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
//                    Path relative = sourcePath.relativize(file);
//                    Path targetFile = targetPath.resolve(relative.toString());
//                    Files.createDirectories(targetFile.getParent());
//                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
//                    return FileVisitResult.CONTINUE;
//                }
//            });
//        } catch (Exception e) {
//            throw new IOException("资源目录解压失败", e);
//        }
//    }


    public static HashMap<Location, org.bukkit.block.BlockState> blockRegenWhenDisabled = new HashMap<>();
    @Override
    public void onDisable() {  //todo 搞config mark dirty 然后最后再保存
        // Plugin shutdown logic
        for (UUID uuid : wither_team.keySet()) {
            Wither wither = (Wither) Bukkit.getEntity(uuid);
            wither.remove();
        }

        for (org.bukkit.block.BlockState blockState : block_moleBlockState.values()) {  //todo emm 如果被技能破坏了然后放了新方块以哪个为准？新方块又被破坏了呢？
            blockState.update(true);
        }
        for (org.bukkit.block.BlockState blockState : blockRegenWhenDisabled.values()) {
            blockState.update(true);
        }
    }


    public static Objective getScoreboard(String name){
        //get the scoreboard of this name
        Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(name);
        return objective;
    }

    public static void addScore(Player player, String name, int score) {
        setScore(player, name, getScore(player, name) + score);
    }





    public static ItemStack setColor(ItemStack stack, Color color) {
        LeatherArmorMeta meta = (LeatherArmorMeta) stack.getItemMeta();
        meta.setColor(color);
        stack.setItemMeta(meta);
        return stack;
    }

    public static List<String> getLore(ItemStack itemStack){
        ItemMeta meta = itemStack.getItemMeta();
        List<String> loresList = new ArrayList<String>();
        loresList = meta.getLore();
        return loresList;
    }

    public static ItemStack setEffect(ItemStack itemstack, PotionEffectType effectType, int duration, int amplifier, boolean ambient, boolean particles) {
        PotionMeta meta = (PotionMeta) itemstack.getItemMeta();
//        meta.getPersistentDataContainer().set();
        meta.addCustomEffect(new PotionEffect(effectType, duration, amplifier, ambient, particles), true);
        itemstack.setItemMeta(meta);
        return itemstack;
    }

    public static ItemStack setEffect(ItemStack itemstack, PotionEffectType effectType, int duration, int amplifier) {
        return  setEffect(itemstack, effectType, duration, amplifier, false, true);
    }

}
