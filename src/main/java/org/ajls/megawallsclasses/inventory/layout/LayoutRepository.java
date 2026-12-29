package org.ajls.megawallsclasses.inventory.layout;

import org.ajls.lib.utils.ConfigU;
import org.ajls.megawallsclasses.ClassEnum;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.ajls.megawallsclasses.customclasses.AbstractCustomClass;
import org.ajls.megawallsclasses.inventory.key.ItemCount;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.ajls.megawallsclasses.inventory.key.ItemKindI;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

public class LayoutRepository {
    //用来对配置读取/写入的


    public static InventoryLayout loadCommonLayout(Player player) {
        String path = "inventory_layouts.players." + player.getUniqueId() + ".common";
        path = "custom_inventory_order." + player.getName();
        Optional<InventoryLayout> commonLayoutOptional = loadLayout(path);
        if (commonLayoutOptional.isPresent()) {
            return commonLayoutOptional.get();
        }
        InventoryLayout defaultInventoryLayout = AbstractCustomClass.getDefaultInventoryLayout();
        return defaultInventoryLayout;
    }

    public static InventoryLayout loadClassLayout(Player player, int classId) {


        String path = "inventory_layouts.players." + player.getUniqueId() + ".classes." + classId;
        path = "class_inventory_order."  + player.getName() + "." + classId;



        Optional<InventoryLayout> optionalClassLayout = loadLayout(path);
        if (optionalClassLayout.isPresent()) {
            return optionalClassLayout.get();
        }

        InventoryLayout commonLayout = loadCommonLayout(player).copy();  //2026.10.15的bug 也就是每次编辑物品都会导致commonlayout加入职业物品 修复
        Map<Integer, ItemCount> commonLayoutMap = commonLayout.getMap();
        AbstractCustomClass customClass = ClassEnum.getClassEnumByClassID(classId).customClass;


        Iterator<Map.Entry<Integer, ItemCount>> iterator = commonLayoutMap.entrySet().iterator();
        //todo 到时候如果保存了自定义物品栏的食物拆分了，超能力职业战争的食物就固定为总量64了怎么办，要想一个办法动态调整不匹配的数量 这里就要探查class的itemKind_itemStack的量的多少然后调整
        while (iterator.hasNext()) {
            Map.Entry<Integer, ItemCount> entry = iterator.next();
            ItemCount itemCount = entry.getValue();
            int slot = entry.getKey();
            int amount = itemCount.getCount();
            ItemKindI itemKindI = itemCount.getKind();
            if (customClass.itemKind_itemStack.get(itemKindI) == null) {  //刺客终于可以给个null了
                iterator.remove();
            }
        }



        for (Map.Entry<ItemKindI, Integer> entry : customClass.classItemKind_totalStacks.entrySet()) {
            ItemKindI itemKindI = entry.getKey();
            int amount = entry.getValue();
            for (int i = 0; i < amount; i++) {
                int freeslot = AbstractCustomClass.findFirstFreeSlot(commonLayout);
                commonLayout.setSlot(freeslot, itemKindI, -1);
            }
        }

        return commonLayout;









//        return loadLayout(path).orElse(ClassEnum.getClassEnumByClassID(classId).customClass.getDefaultInventoryLayout());
    }

    public static InventoryLayout potionCondense(InventoryLayout inventoryLayout) {
        Map<Integer, ItemCount> layoutMap = inventoryLayout.asMap();
        boolean speed = false;
        boolean health = false;
        for (Map.Entry<Integer, ItemCount> entry : new ArrayList<>(layoutMap.entrySet())) {  //防止玩家把血药和速度药拆开了
            int slot = entry.getKey();
            ItemCount itemCount = entry.getValue();
            ItemKindI itemKindI = itemCount.getKind();
            int count = itemCount.getCount();
            if (itemKindI == ItemKindE.SPEED_POTION) {
                if (speed) {
                    inventoryLayout.removeSlot(slot);
                }
                else {
                    ItemCount newItemCount = new ItemCount(itemKindI, -1);
                    inventoryLayout.setSlot(slot, newItemCount);
                    speed = true;
                }

            }
            else if (itemKindI == ItemKindE.HEAL_POTION) {
                if (health) {
                    inventoryLayout.removeSlot(slot);
                }
                else {
                    ItemCount newItemCount = new ItemCount(itemKindI, -1);
                    inventoryLayout.setSlot(slot, newItemCount);
                    health = true;
                }

            }

        }

        return inventoryLayout;
    }

    public static void saveCommonLayout(Player player, InventoryLayout layout) {
        String path = "inventory_layouts.players." + player.getUniqueId() + ".common";
        path = "custom_inventory_order." + player.getName();
        potionCondense(layout);
        saveLayout(path, layout);
    }

    public static void saveClassLayout(Player player, int classId, InventoryLayout layout) {
        String path = "inventory_layouts.players." + player.getUniqueId() + ".classes." + classId;
        path = "class_inventory_order."  + player.getName() + "." + classId;
        saveLayout(path, layout);
    }


    public static void resetCommonLayout(Player player) {
        String path = "inventory_layouts.players." + player.getUniqueId() + ".common";
        path = "custom_inventory_order." + player.getName();
        resetLayout(path);
    }

    public static void resetClassLayout(Player player, int classId) {
        String path = "inventory_layouts.players." + player.getUniqueId() + ".classes." + classId;
        path = "class_inventory_order."  + player.getName() + "." + classId;
        resetLayout(path);
    }



    private static Optional<InventoryLayout> loadLayout(String path) {
        Configuration config = MegaWallsClasses.getPlugin().getConfig();
        ConfigurationSection section = config.getConfigurationSection(path);
        if (section == null) {
            return Optional.empty();
        }

        InventoryLayout layout = new InventoryLayout();
        /*
        common:
            0:
                dsword: 1
         */

        for (String slotString : section.getKeys(false)) {
            int slot = Integer.parseInt(slotString);

            ConfigurationSection slotSection = section.getConfigurationSection(slotString);
            slotSection.getKeys(false).forEach(key -> {
                int count = slotSection.getInt(key);
                ItemKindI itemKindI = ItemKindE.fromId(key);
//                    ConfigurationSection kindSection = slotSection.getConfigurationSection(key);
                layout.setSlot(slot, itemKindI, count);

            });

        }

        return Optional.of(layout);
    }

    private static void saveLayout(String path, InventoryLayout layout) {
        Configuration config = MegaWallsClasses.getPlugin().getConfig();
        config.set(path, null);

        for (Map.Entry<Integer, ItemCount> entry : layout.asMap().entrySet()) {
            config.set(path + "." + entry.getKey() + "." + entry.getValue().getKind().id(), entry.getValue().getCount()); //0:axe:2

        }

        MegaWallsClasses.plugin.saveConfig();
    }

    private static void resetLayout(String path) {
        Configuration config = MegaWallsClasses.getPlugin().getConfig();
        ConfigU.remove(config, path);
    }

    public static InventoryLayout resolve(Player player, AbstractCustomClass customClass) {

        if (customClass == ClassEnum.NONE.customClass) {
            return loadCommonLayout(player);
        }
        return loadClassLayout(player, customClass.getClassEnum().classId);
    }
}
