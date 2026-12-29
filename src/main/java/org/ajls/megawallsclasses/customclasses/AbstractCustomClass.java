package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.classdata.AbstractClassData;
import org.ajls.megawallsclasses.classdata.NoneClassData;
import org.ajls.megawallsclasses.classsystem.ClassConfigManager;
import org.ajls.megawallsclasses.commands.Energetic;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.item.ItemStackProvider;
import org.ajls.megawallsclasses.inventory.key.ItemKind;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.ajls.megawallsclasses.inventory.key.ItemKindI;
import org.ajls.megawallsclasses.inventory.layout.InventoryLayout;
import org.ajls.megawallsclasses.playerdata.PlayerDataManager;
import org.ajls.trackercompass.CompassItemStack;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

import static org.ajls.megawallsclasses.ActiveSkills.transformation_master_active_skill;
import static org.ajls.megawallsclasses.EnergyAccumulate.addEnergy;
import static org.ajls.megawallsclasses.EnergyAccumulate.disableAutoEnergyAccumulation;
import static org.ajls.megawallsclasses.GamemodeUtils.isPlayerPlayable;
import static org.ajls.megawallsclasses.ItemStackModify.*;
import static org.ajls.megawallsclasses.MegaWallsClasses.getPlugin;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getScore;
import static org.bukkit.Bukkit.getWorld;

public abstract class AbstractCustomClass {  //emmm其实可以把这个抽象类implement之前那个接口的，但算了反正一样
    private ClassEnum classEnum = null;  // 存储注入的枚举
    public Map<ItemKindI, ItemStack> itemKind_itemStack = new HashMap<>();  //不同的职业 同类物品对应不同的itemStack
    public static InventoryLayout defaultInventoryLayout = new InventoryLayout();  //直接static，毕竟其他职业以玩家自定义默认物品配置来加载
    public HashMap<ItemKindI, Integer> classItemKind_totalStacks = new HashMap<>();


    public AbstractClassData getClassData(){
        return new NoneClassData();
    }

    AbstractCustomClass() {
    }

    public void setClassEnum(ClassEnum classEnum) {
        this.classEnum = classEnum;
    }

    public ClassEnum getClassEnum() {
        return classEnum;
    }

    // 默认实现：通过枚举获取 classId，再到配置文件读取名称
    public String getClassName() {
        int classId = getClassEnum().classId;
        return ClassConfigManager.getInstance(MegaWallsClasses.getPlugin())
                .getClassName(classId);
    }

    public String getClassShortName() {
        int classId = getClassEnum().classId;
        return ClassConfigManager.getInstance(MegaWallsClasses.getPlugin())
                .getClassShortName(classId);
    }

    public void addCommonItem(ItemKindE itemKindE, ItemStackProvider itemStackProvider, int... indexes) {  //如果没indexes就默认加入第一个空位
        //传入的只能是一维数组 要实现指定位置+数量很麻烦
        ItemStack itemStack = itemStackProvider.getItemStack();
        if (itemStack != null && itemStack.getType() != Material.AIR) {
            ItemStackU.setStringPersistentData(itemStack, NameSpacedKeys.ITEM_TYPE, itemKindE.id());  //注入pdc为了重编辑物品栏时能知道什么在什么位上
            itemKind_itemStack.put(itemKindE, itemStack);
        }

        injectDefaultInventoryLayout(itemKindE, itemStack, indexes);


    }

    public void injectDefaultInventoryLayout(ItemKindI itemKIndI, ItemStack itemStack, int... indexes) {

    }

    public static int findFirstFreeSlot(InventoryLayout layout) {
        boolean[] used = new boolean[36];

        for (int slot : layout.asMap().keySet()) {
            if (slot >= 0 && slot < 36) {
                used[slot] = true;
            }
        }

        for (int i = 0; i < 36; i++) {
            if (!used[i]) {
                return i;
            }
        }

        throw new IllegalStateException("No free inventory slot");
    }

    @Deprecated
    public void addClassItem(ItemStackProvider itemStackProvider) {
        addClassItem(itemStackProvider, 1);

    }

    @Deprecated
    public void addClassItem(ItemStackProvider itemStackProvider, int totalStacks) {
        ItemStack itemStack = itemStackProvider.getItemStack();
        ItemKindI itemKindI = ItemKind.getItemKindFromItemStack(itemStack);
        addClassItem(itemKindI, itemStackProvider, totalStacks);
    }

    //itemKind_itemStack每个类都有，来决定对应类的实例物品
    //inventoryLayout是默认的布局，classItemKind_count决定了职业默认物品以及数量（都是默认的）
    //玩家自己会保存，所以有load的都很简单，只需要查询itemKind_itemStack就行了
    //记得补充从config读取和写入的代码，还有默认没用布局时候获取默认布局的代码（读取玩家的通用默认布局，然后加入职业默认物品的itemKind就行了）
    //todo 记得改成slot: itemKind:count的格式
    //todo 加入自动注册classDiff，排除鱿鱼药和魔女药就行，当然其实如果能区分职业加入的和其他形式获取（鱿鱼药开局自带）的就好了
    //todo 后面加一个bool决定是否注入进classDiff就行 !!这会导致hashmap里面itemStack和method的itemStack不一样，也就是classDiff的问题 所以目前还是通过暴力注册classDiff来解决
    @Deprecated
    public void addClassItem(ItemKindI itemKindI, ItemStackProvider itemStackProvider) {
        addClassItem(itemKindI, itemStackProvider, 1);
    }



    @Deprecated
    public void addClassItem(ItemKindI itemKindI, ItemStackProvider itemStackProvider, int totalStacks) {  //如果没indexes就默认加入第一个空位
        addClassItem(itemKindI, itemStackProvider, totalStacks, false);
    }


    //todo 要什么Provider 直接用{}包裹住itemStack就不会名字重复了
    @Deprecated
    public void addClassItem(ItemKindI itemKindI, ItemStackProvider itemStackProvider, int totalStacks, boolean noClassDiff) {  //如果没indexes就默认加入第一个空位
        addClassItem(itemKindI, itemStackProvider.getItemStack(), totalStacks, noClassDiff);
    }
    ////////////////////////////////////////////////////

    public void addClassItem(ItemStack itemStack) {
        addClassItem(itemStack, 1);
    }

    public void addClassItem(ItemStack itemStack, int totalStacks) {
        ItemKindI itemKindI = ItemKind.getItemKindFromItemStack(itemStack);
        addClassItem(itemKindI, itemStack, totalStacks);
    }

    public void addClassItem(ItemKindI itemKindI, ItemStack itemStack) {
        addClassItem(itemKindI, itemStack, 1);
    }


    public void addClassItem(ItemKindI itemKindI, ItemStack itemStack, int totalStacks) {  //如果没indexes就默认加入第一个空位
        addClassItem(itemKindI, itemStack, totalStacks, false);
    }

    public void addClassItem(ItemKindI itemKindI, ItemStack itemStack, int totalStacks, boolean noClassDiff) {
// 注意：官方文档指出，服务器目前仅支持英语。若要支持其他语言，需要替换服务端jar内的语言文件。
        ItemStackU.setStringPersistentData(itemStack, NameSpacedKeys.ITEM_TYPE, itemKindI.id());  //注入pdc为了重编辑物品栏时能知道什么在什么位上
        if (!noClassDiff) {
            ItemStackU.setStringPersistentData(itemStack, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
        }
//        if (!ItemStackU.containsLore(itemStack, "elaina_potion") && !ItemStackU.containsLore(itemStack, "squid_potion")) {
//            ItemStackU.setStringPersistentData(itemStack, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
//        }

        //暴力去重
        int i = 2;
        while (itemKind_itemStack.containsKey(itemKindI)) {
            itemKindI = ItemKind.getItemKindFromID(itemKindI.id() + i);
            i ++;
        }
        itemKind_itemStack.put(itemKindI, itemStack);
        classItemKind_totalStacks.put(itemKindI, totalStacks);
    }



    public static InventoryLayout getDefaultInventoryLayout() {
        return defaultInventoryLayout;
    }

//    List<LayoutKey> getDefaultLayoutKeys() {
//
//    }


    public void initializeCommonItems() {  //todo addcommon只有none会注入默认物品栏配置，其他的只注入itemKind_itemStack，而不写入物品栏配置
        //这是注入itemKind与ItemStack的映射
        // 只有none使用时候是默认配置+物品对应，那其他class使用的时候就需要对应处理了
        // 比方说addItem只是加入一个hashset，然后根据是initialize还是inject layout来决定

        addCommonItem(ItemKindE.TOOLKIT, () -> {
            ItemStack item = new ItemStack(Material.CLOCK);
            setDisplayName(item, "超级战墙工具箱");
            setClassItem(item);
            return item;
        }, 0);
        addCommonItem(ItemKindE.COMPASS, () -> {
            ItemStack item =  CompassItemStack.trackerCompass.clone();
//            ItemStackModify.setClassItem(item);
            return item;
//            return CompassItemStack.trackerCompass.clone();
        }, 1);
        addCommonItem(ItemKindE.PICKAXE, () -> {
            ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
//            setDisplayName(item, "diamond_pickaxe");
            setUnbreakable(item);
            item.addEnchantment(Enchantment.EFFICIENCY, 3);
            setClassItem(item);
            return item;
        }, 2);
        addCommonItem(ItemKindE.ENDER_CHEST, () -> {
            ItemStack ender_chest = new ItemStack(Material.ENDER_CHEST);
            setClassItem(ender_chest);
            return ender_chest;
        }, 13);
        addCommonItem(ItemKindE.NETHER_STAR, () -> {
            ItemStack nether_star = new ItemStack(Material.NETHER_STAR);
            setClassItem(nether_star);
            return nether_star;
        }, 17);

        addCommonItem(ItemKindE.SWORD, () -> {
//            ItemStack iron_sword = new ItemStack(Material.IRON_SWORD);
////            setDisplayName(iron_sword, "iron_sword");
//            setUnbreakable(iron_sword);
//            iron_sword.addEnchantment(Enchantment.UNBREAKING, 3);
//            setClassItem(iron_sword);
//            return iron_sword;

            return createClassSword();
        }, 5);

        addCommonItem(ItemKindE.FOOD, () -> {
            return createClassFood();
        }, 6);

        addCommonItem(ItemKindE.BOW, () -> {
            return createClassBow();
        }, 7);

        addCommonItem(ItemKindE.SPEED_POTION, () -> {
            return createSpeedPotion();
        }, 10);

        addCommonItem(ItemKindE.HEAL_POTION, () -> {
            return createHealthPotion();
        }, 8);
        addCommonItem(ItemKindE.ARROW, () -> {
            return new ItemStack(Material.ARROW, 64);
        }, 12);
        addCommonItem(ItemKindE.COBBLESTONE, () -> {
            return new ItemStack(Material.COBBLESTONE, 64);
        }, 3, 19, 20, 21);
        addCommonItem(ItemKindE.PLANKS, () -> {
            return new ItemStack(Material.OAK_PLANKS, 64);
        }, 14, 22, 23, 24);
        addCommonItem(ItemKindE.AXE, () -> {
            return new ItemStack(Material.IRON_AXE, 1);
        }, 15);
        addCommonItem(ItemKindE.HAY_BLOCK, () -> {
            return new ItemStack(Material.HAY_BLOCK, 16);
        }, 16);
        addCommonItem(ItemKindE.SQUID_POTION, () -> {
            return ClassItemFactory.squidPotion();
        }, 4);
        addCommonItem(ItemKindE.SHOVEL, () -> {
            return new ItemStack(Material.IRON_SHOVEL, 1);
        }, 17);
        addCommonItem(ItemKindE.HOE, () -> {
            return new ItemStack(Material.IRON_HOE, 1);
        }, 18);


        initializeClassItems();
    }

    public void initializeClassItems() {
//        addClassItem(ItemKind.ELAINA_GOLDEN_CARROT, () -> {
//            return new ItemStack(Material.GOLDEN_CARROT, 1);
//        });
    }


    public void initializePermanentPotionEffects(Player player) {
    }


    //todo backpack拿走就不能放回去了，职业剑如果执意要丢(比如鼠标拿起然后关闭物品栏)也会到这里
    public static void addItem(Player player, ItemStack itemStack) {
        HashMap<Integer, ItemStack> hashMap = player.getInventory().addItem(itemStack);
        ArrayList<ItemStack> list = new ArrayList<>(hashMap.values());
        int i = 0;
        ArrayList<Inventory> backpacks = PlayerDataManager.getPlayerData(player).getBackpacks();
        while (list.size() > 0) {
            itemStack = list.remove(0);

            Inventory inventory;
            if (backpacks.size() <= i) {
                inventory = Bukkit.createInventory(player, 6*9, "page " + i);
                backpacks.add(i, inventory);
            }
            else {
                inventory = backpacks.get(i);
            }

            hashMap = inventory.addItem(itemStack);
            list = new ArrayList<>(hashMap.values());
            i++;
        }
    }




    /**
     * 根据 key 生成真实物品。
     * 大部分职业不需要重写全部，只重写 getSwordMaterial / getBow / getPotionProfile 即可。
     */
    public ItemStack createInventoryItem(ItemKindI kind, int count) {
        ItemStack itemStack = itemKind_itemStack.get(kind).clone();
        if (count > 0) {
            itemStack.setAmount(count);
        }
        return itemStack;
    }

    public static final String CLASS_SAME = "ClassSame";  //比如剑 弓
    public static final String CLASS_DIFF = "ClassDiff";  //比如魔女药 鱿鱼的鱿鱼药
//    public static final String CLASS_NOT_LOAD = "ClassNotLoad";  //比如速度药血药 通用鱿鱼药  不对啊 只要遍历新物品 筛选class Same和class diff加载 当然这之前原物品栏要遍历删除class diff物品


    public ItemStack createClassSword() {
//        ItemStack classSword = new ItemStack(Material.IRON_SWORD);
//        setUnbreakable(classSword);
//        setClassItem(classSword);
//        addLore(classSword, "classSword");
//        classSword.addEnchantment(Enchantment.UNBREAKING, 3);
//        ItemStackU.setStringPersistentData(classSword, NameSpacedKeys.ITEM_CATEGORY, CLASS_SAME);
//        return classSword;


        ItemStack classSword = ClassItemFactory.classSword(Material.IRON_SWORD);
        modifyClassSword(classSword);
        return classSword;

        //可以用ClassItemFactory的模板来快速加载职业武器
    }

    public ItemStack modifyClassSword(ItemStack itemStack) {
        return itemStack;
    }

    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_PORKCHOP, 64);
    }


    public ItemStack superpowerClassSword(Material material) {
        return ClassItemFactory.superpowerClassSword(material, getClassEnum());
    }

    public ItemStack superpowerClassSwordDeathRemoveClassEnchantment(Material material) {
        return ClassItemFactory.superpowerClassSwordDeathRemoveClassEnchantment(material, getClassEnum());
    }



    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.BARRIER, 1);
        ItemStackU.setDisplayName(itemStack, "无职业");  //todo 接入get class name还有职业名称缓存在内存里面
        return itemStack;
    }


    public void initializeClass(Player player) {
        ItemStack helmet = creatClassHelmet();
        ItemStack chestplate = creatClassChestplate();
        ItemStack leggings = creatClassLeggings();
        ItemStack boots = creatClassBoots();
        ItemStack offhand = createClassOffhand();
        PlayerInventory inventory = player.getInventory();
        EntityEquipment entityEquipment = player.getEquipment();
        if (!containsLore(helmet, "dont_load")) {
            player.getInventory().setHelmet(helmet);
        }
        if (!containsLore(chestplate, "dont_load")) {
            player.getInventory().setChestplate(chestplate);
        }
        if (!containsLore(leggings, "dont_load")) {
            player.getInventory().setLeggings(leggings);
        }
        if (!containsLore(boots, "dont_load")) {
            player.getInventory().setBoots(boots);
        }
        player.getInventory().setItemInOffHand(offhand);
        player.setMaxHealth(40); //适配幻变
        initializePermanentPotionEffects(player);
    }


    public ItemStack creatClassHelmet() {
        ItemStack helmet = setUnbreakable(new ItemStack(Material.IRON_HELMET));
        setClassItem(helmet);
        addLore(helmet, "dont_load");
        return helmet;
    }

    public ItemStack creatClassChestplate() {
        ItemStack helmet = setUnbreakable(new ItemStack(Material.IRON_CHESTPLATE));
        setClassItem(helmet);
        addLore(helmet, "dont_load");
        return helmet;
    }

    public ItemStack creatClassLeggings() {
        ItemStack helmet = setUnbreakable(new ItemStack(Material.IRON_LEGGINGS));
        setClassItem(helmet);
        addLore(helmet, "dont_load");
        return helmet;
    }

    public ItemStack creatClassBoots() {
        ItemStack helmet = setUnbreakable(new ItemStack(Material.IRON_BOOTS));
        setClassItem(helmet);
        addLore(helmet, "dont_load");
        return helmet;
    }

    public ItemStack createClassOffhand() {
        return new ItemStack(Material.AIR, 1);
    }


    public ItemStack createClassBow() {
        return ClassItemFactory.classBow();

    }


    public ItemStack createHealthPotion() {
        return ClassItemFactory.healPotion(
                getHealthPotionHp(),
                getHealthPotionAmount()
        );
    }

    public ItemStack createSpeedPotion() {
        return ClassItemFactory.speedPotion(
                getSpeedPotionDurationTicks(),
                getSpeedPotionAmplifier(),
                getSpeedPotionAmount()
        );
    }




    public int getHealthPotionHp() {
        return getClassConfigManager().getHealthPotionHp(getClassEnum().classId);
    }

    public int getHealthPotionAmount() {
        return getClassConfigManager().getHealthPotionAmount(getClassEnum().classId);
    }

    public int getHealthPotionStackAmount() {
        return getClassConfigManager().getHealthPotionStackAmount(getClassEnum().classId);
    }

    public int getSpeedPotionAmount() {
        return getClassConfigManager().getSpeedPotionAmount(getClassEnum().classId);
    }

    public int getSpeedPotionDurationTicks() {
        return getClassConfigManager().getSpeedPotionDurationTicks(getClassEnum().classId);
    }

    public int getSpeedPotionAmplifier() {
        return getClassConfigManager().getSpeedPotionAmplifier(getClassEnum().classId);
    }

    public int getSpeedPotionStackAmount() {
        return getClassConfigManager().getSpeedPotionStackAmount(getClassEnum().classId);
    }

    protected ClassConfigManager getClassConfigManager() {
        return ClassConfigManager.getInstance(MegaWallsClasses.getPlugin());
    }



//    public boolean hasInventoryItem(LayoutKey key) {
//        return getDefaultLayoutKeys().contains(key);
//    }

    public int getPotionCount(ItemKindE kind) {
        if (kind == ItemKindE.HEAL_POTION) return getHealthPotionAmount();
        if (kind == ItemKindE.SPEED_POTION) return getSpeedPotionAmount();
        return 1;
    }


    public boolean isEnchantmentDriven() {
        return false;
    }





//    default String getClassName() {
//        return "没有职业";
//    }
//
//    default String getClassSimpleName() {
//        return "无职";
//    }


    public void test() {

    }

    // ---------------- 抽离：职业专属提示（通用默认实现）----------------
    public void sendSkillReadyMessage(Player player) {
        // 原代码：非3职业的通用提示
        player.sendMessage(ChatColor.GREEN + "终极技能 " + ChatColor.YELLOW + "准备就绪");
    }

    // ---------------- 抽离：职业专属效果（通用默认实现：无效果）----------------
    public void applySkillReadyEffect(Player player) {
        // 普通职业：没有额外效果
        //末影人
    }

//    default void onTridentDamage(Player player) {
//        //老版本溺尸王
//        //todo 写好老版本溺尸王 三叉戟靠忠诚，但是保留命令方块设计（或者加一个不能放置的屏障） 如果背包满也会自动进入屏障 然后触发主动6秒内打中人才行（非扔出），或者不触发满能量打中人也行
//    }

    public void tryActiveSkill(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        if (tryActiveSkillJudge(player, activeSkillType)) {
            tryActiveSkill2(player, activeSkillType);
        }
    }

    public boolean tryActiveSkillJudge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {  // //处理左键弓这些是不是activeskill而不是恶灵骑士
        return true;
    }

    public void tryActiveSkill2(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {   //
        if (Energetic.energeticPlayers.contains(player.getUniqueId())) {
            addEnergy(player,114514);
        }
        if (tryActiveSkill2Judge(player, activeSkillType)) {
            tryActiveSkill3(player, activeSkillType);
        }
        else {
            player.sendMessage(ChatColor.RED + "差 " + ChatColor.YELLOW + (100 - getScore(player, "energy")) + ChatColor.RED + " 能量");
        }
    }

    public boolean tryActiveSkill2Judge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {  //处理能量问题,直接搞一个config处理能量问题也行,特殊职业直接Override，默认就读config的能量上限就好了

        if (getScore(player, "energy") >= 100 ) {
            return true;
        }
        return false;

    }


    public void tryActiveSkill3(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        if (isPlayerPlayable(player)) {
            boolean activeSuccess = false;

            activeSuccess = activeSkill(player);
            if (activeSuccess) {
                disableAutoEnergyAccumulation(player);
            }
            if (ClassU.isTransformationMaster(player) && activeSuccess) { // snowman should use return boolean to judge
                transformation_master_active_skill(player);
            }
            addEnergy(player, 0);  //自动刷新能量状态 1 反正放大招都要扣能量 当然不排除有职业附近没有敌人释放失败 但是这样省心
        }
        else {
            player.sendMessage("死了还想通灵?");
        }
        if (getScore(player, "energy") < 100) {
            BukkitTask task = MyListener.player_activeSkillReady.remove(player.getUniqueId());
            if (task != null) {
                task.cancel();
            }
        }
    }

    public boolean activeSkill(Player player) {
        boolean activeSuccess = false;
        if (getScore(player, "energy") >= 100 ) {
//            if (MegaWallsClasses.getScore(player, "energy") >= 100 ) {
//                BukkitTask task1 = tasks.remove(player.getUniqueId()); // remove from map if exist
//                if(task1 != null) { // task found
//                    task1.cancel();
//                }
//            }
            if (getScore(player, "class") == 3) {  //todo 搞一个d服版本骷髅
                player.sendMessage( ChatColor.AQUA + "射箭自动触发");
            }
            else if (getScore(player, "class") != 3) {
                activeSuccess = activeSkill(player);
            }

        }
//        else if ((MegaWallsClasses.getScore(player, "energy") < 100 && MegaWallsClasses.getScore(player, "class") == 28)){
//            player.sendMessage("我知道你是特殊职业可以标记玩家但我不会写代码");
//            if (getNearbyPlayers(player, 20 ,1).get(0) != null) {
//                Player player1 = getNearbyPlayers(player, 20 ,1).get(0);
//                if (skeleton_lord_player.containsKey(player.getUniqueId())) {
//                    skeleton_lord_player.remove(player.getUniqueId());
//                }
//                skeleton_lord_player.put(player.getUniqueId(), player1.getUniqueId());
//                player.sendMessage("你标记了" + player1.getName());
//                player1.sendMessage("你被" + player.getName() + "标记了");
//            }
//            else {
//                player.sendMessage("周围没人");
//            }
//        }
        else {
//            player.sendMessage(ChatColor.RED + "差 " + ChatColor.YELLOW + (100 - getScore(player, "energy")) + ChatColor.RED + " 能量");
            //注释掉因为abstractCustomClass里面就有了
            //todo 查查ec会不会添加音效，要不然添加音效会不会很吵
        }
        return activeSuccess;
    }

    // ===================== 新增：三叉戟发射事件方法 =====================
    // 默认空实现：其他职业完全不用管，只有溺尸王重写
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        // 普通职业：无任何逻辑
    }

    public void onProjectileHit(ProjectileHitEvent event, Player player) {}

//    default void onTridentDamage(EntityDamageByEntityEvent event) {
//
//    }

    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {

    }


    public void onPlayerPickupArrow(PlayerPickupArrowEvent event) {

    }

    public void onEntityCombustByEntity(EntityCombustByEntityEvent event) {

    }

    public void onPlayerMove(PlayerMoveEvent event) {

    }

    public void onEntityShootBow(EntityShootBowEvent event) {

    }


}
