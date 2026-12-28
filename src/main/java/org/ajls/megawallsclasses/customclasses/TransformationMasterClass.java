package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.lib.utils.PotionU;
import org.ajls.lib.utils.RandomUtils;
import org.ajls.megawallsclasses.ClassEnum;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.ajls.megawallsclasses.inventory.key.ItemKindI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;

import static org.ajls.megawallsclasses.customclasses.SkyMessengerClass.createCustomFirework;

public class TransformationMasterClass extends AbstractCustomClass {

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassItemDefault(Material.GOLDEN_HELMET);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassItemDefault(Material.GOLDEN_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassItemDefault(Material.GOLDEN_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassItemDefault(Material.GOLDEN_BOOTS);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.COOKED_MUTTON, 64);
    }


    @Override
    public void initializeClassItems() {
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.STRONG_HEALING);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.LINGERING_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_FIRE_RESISTANCE);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.SPLASH_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_LEAPING);
            return potion;
        });
        addClassItem(() -> {
            ItemStack potion = new ItemStack(Material.LINGERING_POTION, 1);
            PotionU.setBasePotionTye(potion, PotionType.LONG_WEAKNESS);
            return potion;
        });

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE, 1);
        ItemStackU.setDisplayName(itemStack, ChatColor.GREEN + "幻" +  ChatColor.BLUE + "变" + ChatColor.RED + "大" + ChatColor.LIGHT_PURPLE + "师");
        return itemStack;
    }

    public static int ENCHANTMENT_COUNT = 3; //3，强化后3~5随机
    public static ClassEnum forcedClassEnum = null;
    @Override
    public void initializePermanentPotionEffects(Player player) {
        player.setMaxHealth(40 * 0.8);
        //todo 原版这里是附魔驱动的 手持就是 不手持就是正常

        ClassEnum[] selectedClassEnums = new ClassEnum[3];
        ArrayList<ClassEnum> validClassEnums = new ArrayList<>();
        for (ClassEnum classEnum : ClassEnum.values()) {
            if (classEnum.classId > 2000 && classEnum.classId < 3000 && classEnum != ClassEnum.TRANSFORMATION_MASTER) {
                validClassEnums.add(classEnum);
            }
        }
        ItemStack classSword = getClassSwordInInventory(player);

        boolean dontChangeSword = false;
        for (int i = 0; i < ENCHANTMENT_COUNT; i++) {
            int randomResult =  RandomUtils.getRandom().nextInt(validClassEnums.size());
            ClassEnum classEnum;
            if (forcedClassEnum != null && forcedClassEnum != ClassEnum.NONE) {
                classEnum = forcedClassEnum;
            }
            else {
                classEnum = validClassEnums.remove(randomResult);
            }

            classEnum.customClass.modifyClassSword(classSword);
            classEnum.customClass.initializePermanentPotionEffects(player);
            if (classEnum == ClassEnum.LUNAR_REACH) {
//                LunarReachClass.applyLunarReach(getClassSwordInInventory(player));
            }
            else if (classEnum == ClassEnum.BOMBING_MANIAC) {
                getClassHelmet(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
                getClassChestplate(player).addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 4);  //天空使者鞘翅
                getClassLeggings(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
                getClassBoots(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
            }
            else if (classEnum == ClassEnum.GRAVITATIONAL_TURBULENCE) {
                player.getInventory().addItem(ClassEnum.GRAVITATIONAL_TURBULENCE.customClass.itemKind_itemStack.get(ItemKindE.SWORD));
            }
            else if (classEnum == ClassEnum.HIM) {
                getClassSwordInInventory(player).setType(Material.NETHERITE_SWORD);
                getClassHelmet(player).setType(Material.NETHERITE_HELMET);
                getClassChestplate(player).setType(Material.NETHERITE_CHESTPLATE);
                getClassLeggings(player).setType(Material.NETHERITE_LEGGINGS);
                getClassBoots(player).setType(Material.NETHERITE_BOOTS);
                player.getInventory().addItem(ClassEnum.HIM.customClass.createClassFood());
            }
            else if (classEnum == ClassEnum.SKY_MESSENGER) {
                AbstractCustomClass.addItem(player, ClassEnum.SKY_MESSENGER.customClass.creatClassChestplate());
                player.getInventory().addItem(ClassEnum.SKY_MESSENGER.customClass.createClassFood());


                //todo 代码重复 看能不能代码复用  比如用包装类包装itemstack itemKind totalStacks什么的 然后职业只是初始化这个包装的array，然后初始化代码中一起解包传入addClassItem
                //todo 或者addClassItem就打包参数到array里面 然后直接查array就行
                {
                    ItemStack egg = new ItemStack(Material.EGG, 16);
                    ItemStackU.setStringPersistentData(egg, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
                    addItem(player, egg); //levi 2 8
                }
                {
                    addItem(player, createCustomFirework(Color.GRAY));
                    addItem(player, createCustomFirework(Color.BLACK));
                    addItem(player, createCustomFirework(Color.YELLOW));
                    addItem(player, createCustomFirework(Color.ORANGE));
                    addItem(player, createCustomFirework(Color.LIME));
                }

                getClassHelmet(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
                getClassLeggings(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
                getClassBoots(player).addEnchantment(Enchantment.BLAST_PROTECTION, 4);
            }
            else if (classEnum == ClassEnum.SKELETON_KNIGHT) {
                getClassOffhand(player).setType(Material.SHIELD);
            }
            selectedClassEnums[i] = classEnum;
            ClassEnum.addClassEnchantment(classSword, classEnum);
        }


    }



    //todo 适配自定义盔甲顺序
    public ItemStack getClassHelmet(Player player) {
        return player.getInventory().getHelmet();
    }
    public ItemStack getClassChestplate(Player player) {
        return player.getInventory().getChestplate();
    }
    public ItemStack getClassLeggings(Player player) {
        return player.getInventory().getLeggings();
    }
    public ItemStack getClassBoots(Player player) {
        return  player.getInventory().getBoots();
    }

    public ItemStack getClassOffhand(Player player) {
        return player.getInventory().getItemInOffHand();
    }

    public ItemStack getClassItemInInventory(Player player, ItemKindI itemKindI) {
        String itemType = itemKindI.id();
        PlayerInventory playerInventory = player.getInventory();
        for (int i2 = 0; i2 < playerInventory.getSize(); i2++) {
            ItemStack playerItemStack = playerInventory.getItem(i2);
            String playerItemType = ItemStackU.getStringPersistentData(playerItemStack, NameSpacedKeys.ITEM_TYPE);
            if (playerItemType != null) {
                if (playerItemType.equals(itemType)) {
                    return playerItemStack;
                }
            }
        }
        Bukkit.broadcastMessage("幻变大师没找到职业物品我绷不住了");
        return null;
    }

    public ItemStack getClassSwordInInventory(Player player) {
        String itemType = ItemKindE.SWORD.toString();
        PlayerInventory playerInventory = player.getInventory();
        for (int i2 = 0; i2 < playerInventory.getSize(); i2++) {
            ItemStack playerItemStack = playerInventory.getItem(i2);
            String playerItemType = ItemStackU.getStringPersistentData(playerItemStack, NameSpacedKeys.ITEM_TYPE);
            if (playerItemType != null) {
                if (playerItemType.equals(itemType)) {
                    return playerItemStack;
                }
            }
        }
        Bukkit.broadcastMessage("幻变大师没找到剑我绷不住了");
        return null;
    }
}
