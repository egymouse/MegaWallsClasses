package org.ajls.megawallsclasses.listeners;

import org.ajls.megawallsclasses.ClassEnum;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;

import java.util.Iterator;

public class DisableOffHandListener implements Listener {

    public static boolean disableOffHand(Player player){
        if (player.getGameMode() == GameMode.CREATIVE){ return false; }
//        if (ClassEnum.getClassEnumByPlayer(player) == ClassEnum.IMMORTAL_REDEMPTION) {
//            return true;
//        }
        return false;
    }
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (!disableOffHand(event.getPlayer())) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage(ChatColor.RED + "swap hand items is disabled");
    }


    //todo 研究为什么创造模式setCancelled虽然可以阻止原来物品被移动，但是鼠标上会有新的物品，好像就是两个力把原来的物品拉分裂了，一个给创造拿走，另一个还在原地
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player)event.getWhoClicked();
            if (!disableOffHand(player)) return;
            Inventory inventory = event.getInventory();
            if (inventory.getType() == InventoryType.CRAFTING &&
                    event.getSlot() == 40) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "offhand click is disabled");
                return;
            }
            if (event.getAction() == InventoryAction.HOTBAR_SWAP)
                if (event.getHotbarButton() == -1) {
                    event.setCancelled(true);
                    player.sendMessage(ChatColor.RED + "offhand swap is disabled");
                    return;
                }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player)event.getWhoClicked();
            if (!disableOffHand(player)) return;
            Inventory inventory = event.getInventory();
            if (inventory.getType() == InventoryType.CRAFTING) {
                for (Iterator<Integer> iterator = event.getInventorySlots().iterator(); iterator.hasNext(); ) {
                    int slots = ((Integer)iterator.next()).intValue();
                    if (slots == 40) {
                        event.setCancelled(true);
                        player.sendMessage(ChatColor.RED + "offhand drag is disabled");
                        break;
                    }
                }
            }
        }
    }
}
