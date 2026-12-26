//package org.ajls.megawallsclasses.packetlisteners;
//
//import com.comphenix.protocol.PacketType;
//import com.comphenix.protocol.ProtocolLibrary;
//import com.comphenix.protocol.events.ListenerPriority;
//import com.comphenix.protocol.events.PacketAdapter;
//import com.comphenix.protocol.events.PacketContainer;
//import com.comphenix.protocol.events.PacketEvent;
//import com.comphenix.protocol.wrappers.WrapperPlayServerSetSlot;
//import com.comphenix.protocol.wrappers.WrapperPlayServerWindowItems;
//import org.bukkit.Material;
//import org.bukkit.enchantments.Enchantment;
//import org.bukkit.inventory.ItemStack;
//import org.bukkit.inventory.meta.ItemMeta;
//import org.bukkit.plugin.Plugin;
//
//import java.util.Map;
//
//public class BadEnchantFilter extends PacketAdapter {
//
//    public BadEnchantFilter(Plugin plugin) {
//        super(plugin, ListenerPriority.HIGHEST,
//                PacketType.Play.Server.SET_SLOT,
//                PacketType.Play.Server.WINDOW_ITEMS);
//    }
//
//    @Override
//    public void onPacketSending(PacketEvent event) {
//        PacketContainer packet = event.getPacket();
//        PacketType type = event.getPacketType();
//
//        if (type == PacketType.Play.Server.SET_SLOT) {
//            WrapperPlayServerSetSlot wrapper = new WrapperPlayServerSetSlot(packet);
//            ItemStack item = wrapper.getSlotData();
//            ItemStack cleaned = cleanBadEnchants(item);
//            if (cleaned != null) {
//                wrapper.setSlotData(cleaned);
//                event.setPacket(wrapper.getHandle());
//            }
//        } else if (type == PacketType.Play.Server.WINDOW_ITEMS) {
//            WrapperPlayServerWindowItems wrapper = new WrapperPlayServerWindowItems(packet);
//            ItemStack[] items = wrapper.getItems();
//            boolean changed = false;
//            for (int i = 0; i < items.length; i++) {
//                ItemStack cleaned = cleanBadEnchants(items[i]);
//                if (cleaned != null) {
//                    items[i] = cleaned;
//                    changed = true;
//                }
//            }
//            if (changed) {
//                wrapper.setItems(items);
//                event.setPacket(wrapper.getHandle());
//            }
//        }
//    }
//
//    /**
//     * 检查并清洗非法附魔。
//     * 返回 null 表示物品本身无需修改（或为 null/空气）。
//     * 返回新的 ItemStack 表示已清洗。
//     */
//    private ItemStack cleanBadEnchants(ItemStack item) {
//        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
//            return null;
//        }
//        ItemMeta meta = item.getItemMeta();
//        if (meta == null || !meta.hasEnchants()) {
//            return null;
//        }
//
//        Map<Enchantment, Integer> enchants = meta.getEnchants();
//        boolean dirty = false;
//
//        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
//            int level = entry.getValue();
//            // 核心判断：等级不在 1..255 范围内，或命中你的黑名单
//            if (level < 1 || level > 255) {
//                meta.removeEnchant(entry.getKey());
//                dirty = true;
//            }
//        }
//
//        if (!dirty) {
//            return null; // 没有非法附魔，无需修改
//        }
//
//        ItemStack cleaned = item.clone();
//        cleaned.setItemMeta(meta);
//        return cleaned;
//    }
//}