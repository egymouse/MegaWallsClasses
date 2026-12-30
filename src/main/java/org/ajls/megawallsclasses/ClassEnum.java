package org.ajls.megawallsclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.ScoreboardU;
import org.ajls.megawallsclasses.customclasses.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public enum ClassEnum {
    //todo 还有我在像对于不同类型的职业（比如默认职业，搞笑职业，老版本职业）来分个类，但是classId就会出现断层，这怎么解决？ 可以增加Category字段，无论是int还是新的Enum都行 public Enum Category
    NONE(0, new NoneClass()),  //无职转生
    ZOMBIE(1, new ZombieClass()),
    HEROBRINE(2, new HerobrineClass()),
    SKELETON(3, new SkeletonClass()),
    ENDERMAN(4, new EndermanClass()),
    NULL(5, new NullClass()),
    DREAD_LORD(6, new DreadlordClass()),
    ENTITY_303(7, new Entity303Class()),
    CREEPER(8, new CreeperClass()),
    UNDEAD_KNIGHT(9, new UndeadKnightClass()),
    DROWNKING(10, new DrownkingClass()), //DrownkingOldClass()
    SPIDER(11, new SpiderClass()),
    SHAMAN(12, new ShamanClass()),
    SNOWMAN(13, new SnowmanClass()),
    MOLE(14, new MoleClass()),
    ELAINA(15, new ElainaClass()),
    SQUID(18, new SquidClass()),


//    COW,
//    GOLEM,
    SKELETON_LORD(28, new SkeletonLordClass()),
    TRANSFIGURATION_MASTER(29, new TransfigurationMasterClass()),
    WARDEN(30, new WardenClass()),
    GHOST_RIDER(31, new GhostRiderClass()),
//    NAC, //not a class


    SHARK(209, new SharkClass()),

    WITHER_KNIGHT(216, new WitherKnightClass()),
    CAVE_SPIDER(217, new CaveSpiderClass()),




    ASSASSIN(303, new AssassinClass()),
    ANGEL(306, new AngelClass()),
    DRAGON(311, new DragonClass()),  //todo 改成每个玩家一个职业instance 存储在Playerdata里面


//    PVP(1001, new PVPClass()),;

    WITHER_GUARDIAN(2001, new WitherGuardianClass()), //附魔驱动
    REPEATING_CROSSBOW(2002, new RepeatingCrossbowClass()),  //附魔驱动
    LUNAR_REACH(2003, new LunarReachClass()),  //特殊武器(附魔驱动) tf给武器加属性就行
    IMMORTAL_REDEMPTION(2004, new ImmortalRedemptionClass()), //附魔驱动
    BOMBING_MANIAC(2005, new BombingManiacClass()), //老版本职业 tf特判一下
    GRAVITATIONAL_TURBULENCE(2006, new GravitationalTurbulenceClass()), //老版本职业
    KNOCKBACK_SUPERMAN(2007, new KnockbackSupermanClass()), //特殊武器(附魔) //done 求证一下击退超人超能力职业战争有没有附魔 没有 只有消失诅咒
    BLOODSUCKING_GHOST(2008, new BloodsuckingGhostClass()),  //武器耐久检测(附魔)
    STEALTH_ASSASSIN(2009, new StealthAssassinClass()),  //老职业 药水效果驱动型  其实应该不给武器的但是用mw铁剑手动改伤害也不错  //todo 怎么适配幻变
    SUPERMAN(2010, new SupermanClass()),  //效果而已(老版本职业)
    HIM(2011, new HimClass()),  //装备压制而已还有滚木附魔(当前算老版本职业，附魔有用了就附魔驱动)
    POTION_MASTER(2012, new PotionMasterClass()),  //附魔驱动
    IMMOBILIZATION_GENE(2013, new ImmobilizationGeneClass()),  //附魔驱动
    SKY_MESSENGER(2014, new SkyMessengerClass()),  //老版本 有特殊物品
    HEART_OF_THE_SEA(2015, new HeartOfTheSeaClass()), //老版本 但是有enchant检测  //todo 增加上冰和下海逻辑
    LASER_EYE(2016, new LaserEyeClass()),  //附魔驱动
    ENCHANTMENT_PIONEER(2017, new EnchantmentPioneerClass()),  //附魔驱动
    SKELETON_KNIGHT(2018, new SkeletonKnightClass()),  //装备压制而已，//todo 到时候骷髅马加入了给幻变加一个
    NANO_MAGNETISM(2019, new NanoMagnetismClass()),  //附魔驱动


    TRANSFORMATION_MASTER(2036, new TransformationMasterClass()),



    PHOTOGRAPHER(3001, new PhotographerClass()),


    BLIGHT(5001, new BlightClass()),


    TF(3077, new TransfigurationMasterClass());



    public final int classId;
    public final AbstractCustomClass customClass;


    public static String getClassEnchantmentString(ClassEnum classEnum) {
        return classEnum.name();
    }

    public static ItemStack addClassEnchantment(ItemStack itemStack, ClassEnum classEnum) {
        ItemStackU.addLore(itemStack, getClassEnchantmentString(classEnum));
        ItemStack classSelectionItemStack = classEnum.customClass.getClassSelectionItemStack();
        ItemStackU.addLore(itemStack, classSelectionItemStack.getDisplayName());
        return itemStack;
    }

    public static ItemStack removeClassEnchantment(ItemStack itemStack, ClassEnum classEnum) {
         ItemStackU.removeLore(itemStack, getClassEnchantmentString(classEnum), true);
        ItemStack classSelectionItemStack = classEnum.customClass.getClassSelectionItemStack();
         return ItemStackU.removeLore(itemStack, classSelectionItemStack.getDisplayName(), true);
    }


    public static boolean hasClassEnchantment(ItemStack itemStack, ClassEnum classEnum) {
        return ItemStackU.containsLore(itemStack, getClassEnchantmentString(classEnum));
    }


    public static boolean hasClassEnchantment(Player player, ClassEnum classEnum) {
        ItemStack itemStackInMainHand = player.getInventory().getItemInMainHand();
        ItemStack helmet = player.getInventory().getHelmet();
        ItemStack chestplate = player.getInventory().getChestplate();
        ItemStack leggings = player.getInventory().getLeggings();
        ItemStack boots = player.getInventory().getBoots();
        boolean containsClassEnchantment = ClassEnum.hasClassEnchantment(itemStackInMainHand, classEnum)
                || ClassEnum.hasClassEnchantment(helmet, classEnum)
                || ClassEnum.hasClassEnchantment(chestplate, classEnum)
                || ClassEnum.hasClassEnchantment(leggings, classEnum)
                || ClassEnum.hasClassEnchantment(boots, classEnum);
        return containsClassEnchantment;
    }

    public static boolean hasClassEnchantmentLenient(Player player, ClassEnum classEnum) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (ClassEnum.hasClassEnchantment(itemStack, classEnum)) {
                return true;
            }
        }

        if (ClassEnum.hasClassEnchantment(player.getOpenInventory().getCursor(), classEnum)) {
            return true;
        }

        Inventory topInv = player.getOpenInventory().getTopInventory();
        if (topInv.getType() == InventoryType.CRAFTING) {
            for (int slot = 1; slot <= 4; slot++) {
                ItemStack ingredient = topInv.getItem(slot);
                if (ClassEnum.hasClassEnchantment(ingredient, classEnum)) {
//                    Bukkit.broadcastMessage(slot + "");
                    return true;
                }
            }
        }
        return false;
    }



    //是对应职业或者tf有对应职业的enchant，用于暴力if判断
    public static boolean isClassOrTF(Player player, ClassEnum classEnum) {
        ClassEnum playerClassEnum = getClassEnumByPlayer(player);
        if  (playerClassEnum == classEnum) {return true;}
        if (playerClassEnum != ClassEnum.TRANSFORMATION_MASTER) {return false;}
        return hasClassEnchantmentLenient(player, classEnum);
    }


    ClassEnum(int classId, AbstractCustomClass abstractCustomClass) {
        this.classId = classId;
        this.customClass = abstractCustomClass;
        this.customClass.setClassEnum(this);  // 同样为默认实现注入

//        this.customClass.createItemStackForItemKind();
    }

//    ClassEnum(int classId) {  //不行，这样会导致无职的classEnum混乱
//        this(classId, new NoneClass());  //到时候可以给无职专门分配一个职业来玩玩
//    }




    // ===================== 核心：根据ID查找 =====================
    // 1. 静态Map缓存：类加载时就把ID和枚举绑定好，查找速度极快（O(1)）
    private static final Map<Integer, ClassEnum> ClassID_ClassEnum;
    static {
        ClassID_ClassEnum = Arrays.stream(values())
                .collect(Collectors.toMap(
                        job -> job.classId,   // Key：职业ID
                        job -> job          // Value：枚举对象
                ));

        for (ClassEnum ce : ClassEnum.values()) {
            ce.customClass.initializeCommonItems();  //等enum的map全部初始化后再执行
        }
    }

    /**
     * 根据 classID 获取职业枚举（推荐使用！）
     * @param classID 职业ID
     * @return 对应的枚举，找不到返回null
     */
    public static ClassEnum getClassEnumByClassID(int classID) {
        ClassEnum classEnum = ClassID_ClassEnum.get(classID);
        if (classEnum == null) {
//            Bukkit.broadcastMessage("有人无职转生了bruh");
            Bukkit.broadcastMessage("有人正在尝试新职业" + classID);
//            throw new IllegalArgumentException("无效的职业ID：" + classID);
            return NONE;
        }
        return classEnum;
    }

    // 核心：通过积分榜分数获取职业（唯一判断逻辑）
    public static AbstractCustomClass getCustomClassByClassID(int classScore) {
//        for (ClassEnum factory : values()) {
//            if (factory.classId == classScore) {
//                return factory.customClass;
//            }
//        }
//        return WARRIOR.job; // 默认职业
//
//
        ClassEnum classEnum = getClassEnumByClassID(classScore);
        return classEnum.customClass;
    }

    public static AbstractCustomClass getCustomClassByPlayer(Player player) {
        int classScore = ScoreboardU.getScore(player, "class");
        return getCustomClassByClassID(classScore);
    }

    public static ClassEnum getClassEnumByPlayer(Player player) {
        int classScore = ScoreboardU.getScore(player, "class");
        return getClassEnumByClassID(classScore);
    }

    public static ArrayList<ClassEnum> getSuperpowerClassEnumsByPlayer(Player player) {
        ArrayList<ClassEnum> classEnums = new ArrayList<>();
        ClassEnum classEnum = getClassEnumByPlayer(player);
        if (!classEnum.customClass.isEnchantmentDriven()) {
            classEnums.add(classEnum);
        }

        boolean isTF = classEnum == TRANSFORMATION_MASTER;


        for (ClassEnum itClassEnum : ClassEnum.values()) {
            if (itClassEnum.customClass.isEnchantmentDriven()) {
                if (hasClassEnchantment(player, itClassEnum)) {
                    classEnums.add(itClassEnum);
                }
            }
            else {
                if (hasClassEnchantmentLenient(player, itClassEnum)) {
                    classEnums.add(itClassEnum);
                }
            }
        }

        classEnums = new ArrayList<>(new HashSet<>(classEnums));
        return classEnums;
    }



    public enum ClassMinecraftVersionEnum {  //职业要指定版本来正常伤害结算
        JAVA_OLD,
        JAVA_NEW,
        BEDROCK
    }

    public enum ClassCategoryEnum {
        EASE_CATION(114514),
        DO_MC_ER_NORMAL(200),
        DO_MC_ER_LEGENDARY(300),
        SELFMADE(0),
        FANMADE(100);

        ClassCategoryEnum(int offset) {
        }

    }

}

