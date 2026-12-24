package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SkyMessengerClass extends AbstractCustomClass{
    //execute @a[scores={job=5}] ~ ~ ~ effect @a[r=4,rm=1] levitation 2 2

//    public static HashMapInteger<UUID>

    //todo 黄心cd1秒可能，然后过了cd interact火箭（不一定要飞）就能获得4hp黄心和提高4hp基础上限，然后如果超x秒没有续黄心(或者黄心全部每了)就重置到0的基础黄心上限

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.NETHERITE_SWORD);
        classSword.addEnchantment(Enchantment.UNBREAKING, 3);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_HELMET);
        helmet.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        helmet.addEnchantment(Enchantment.UNBREAKING, 3);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.ELYTRA);
        chestplate.addEnchantment(Enchantment.UNBREAKING, 3);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_LEGGINGS);
        leggings.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_BOOTS);
        boots.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
        boots.addEnchantment(Enchantment.FEATHER_FALLING, 4);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.CHORUS_FRUIT, 64);
    }

    @Override
    public void initializeClassItems() {
        addClassItem(() -> {
            ItemStack egg = new ItemStack(Material.EGG, 16);
            ItemStackU.setStringPersistentData(egg, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
            return egg;  //levi 2 8
        });
        addClassItem(() -> {
            return createCustomFirework(Color.GRAY);
        });
        addClassItem(() -> {
            return createCustomFirework(Color.BLACK);
        });
        addClassItem(() -> {
            return createCustomFirework(Color.YELLOW);
        });
        addClassItem(() -> {
            return createCustomFirework(Color.ORANGE);
        });
        addClassItem(() -> {
            return createCustomFirework(Color.LIME);
        });
        //todo 这里itemKind重复了
    }


    @Override
    public void initializePermanentPotionEffects(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, -1, 0, false, false));
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.FIREWORK_ROCKET, 1);
        ItemStackU.setDisplayName(itemStack, "天空使者");
        return itemStack;
    }

    public static ItemStack createCustomFirework(Color color) {
        // 1. 创建烟花火箭物品 (Material.FIREWORK_ROCKET)
        ItemStack firework = new ItemStack(Material.FIREWORK_ROCKET, 64);


        // 3. 获取并设置烟花专有元数据 (飞行时间 & 爆炸效果)
        FireworkMeta fireworkMeta = (FireworkMeta) firework.getItemMeta();
        if (fireworkMeta != null) {
            // 设置飞行时间 (对应图中的 "飞行时间: 1")
            fireworkMeta.setPower(1);

            // 构建爆炸效果 (对应图中的 "小型球状" 和 "淡灰色")
            FireworkEffect effect = FireworkEffect.builder()
                    .with(FireworkEffect.Type.BALL) // 小型球状 (SMALL_BALL)
                    .withColor(color)          // 淡灰色
                    .build();
            fireworkMeta.addEffect(effect);

            // 将设置好的烟花元数据应用到物品上
            firework.setItemMeta(fireworkMeta);
        }

        ItemStackU.setStringPersistentData(firework, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);

        return firework;
    }


}
