package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class LunarReachClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        //todo https://chat.deepseek.com/a/chat/s/df5d41c7-5759-47fd-a415-c7b03d5be362 数据组件会覆盖原版伤害
        /*
        public static ItemStack setCustomAttributes(ItemStack itemStack) {
    ItemMeta meta = itemStack.getItemMeta();
    if (meta == null) return itemStack;

    // 1. 先使用原版key恢复/设置攻击伤害和攻击速度
    // 注意：这里的数值需要根据你的平衡性设计来设定，并非铁剑原版数值
    AttributeModifier damageMod = new AttributeModifier(
        NamespacedKey.minecraft("base_attack_damage"), // 关键：使用原版key
        6.0, // 铁剑的原版攻击伤害加成是6
        AttributeModifier.Operation.ADD_NUMBER,
        EquipmentSlotGroup.MAINHAND // 1.21推荐指定装备槽位
    );
    meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, damageMod);

    AttributeModifier speedMod = new AttributeModifier(
        NamespacedKey.minecraft("base_attack_speed"),
        -2.4, // 铁剑的原版攻击速度加成
        AttributeModifier.Operation.ADD_NUMBER,
        EquipmentSlotGroup.MAINHAND
    );
    meta.addAttributeModifier(Attribute.GENERIC_ATTACK_SPEED, speedMod);

    // 2. 现在再添加你的自定义交互距离属性
    meta.addAttributeModifier(Attribute.PLAYER_BLOCK_INTERACTION_RANGE,
        new AttributeModifier(new NamespacedKey(plugin, "block_range_bonus"),
            10, AttributeModifier.Operation.ADD_NUMBER));
    meta.addAttributeModifier(Attribute.PLAYER_ENTITY_INTERACTION_RANGE,
        new AttributeModifier(new NamespacedKey(plugin, "entity_range_bonus"),
            10, AttributeModifier.Operation.ADD_NUMBER));

    itemStack.setItemMeta(meta);
    return itemStack;
}
         */
        ItemStack classSword = this.superpowerClassSword(Material.IRON_SWORD);
        return classSword;
    }

    @Override
    public ItemStack modifyClassSword(ItemStack itemStack) {
        return applyLunarReach(itemStack);
    }

    public static ItemStack applyLunarReach(ItemStack classSword){
        ItemStackU.setAttributePlayerBlockRange(classSword, 10);
        ItemStackU.setAttributePlayerEntityRange(classSword, 10);

        ItemMeta itemMeta = classSword.getItemMeta();

        AttributeModifier damageMod = new AttributeModifier(
                NamespacedKey.minecraft("base_attack_damage"), // 关键：使用原版key
                5.0, // 铁剑的原版攻击伤害加成是6
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlotGroup.MAINHAND
        );
        itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, damageMod);
        classSword.setItemMeta(itemMeta);
        return classSword;
    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassItemDefault(Material.LEATHER_HELMET);
        ItemStackU.setLeatherArmorColor(helmet, Color.ORANGE);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassItemDefault(Material.LEATHER_CHESTPLATE);
        ItemStackU.setLeatherArmorColor(chestplate, Color.ORANGE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassItemDefault(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.ORANGE);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassItemDefault(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.ORANGE);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.PUMPKIN_PIE, 64);
    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.END_STONE, 1);
        ItemStackU.setDisplayName(itemStack, "九天揽月");
        return itemStack;
    }
}
