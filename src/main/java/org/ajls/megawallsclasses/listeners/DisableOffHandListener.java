package org.ajls.megawallsclasses.listeners;

import org.ajls.megawallsclasses.ClassEnum;
import org.bukkit.ChatColor;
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
        if (ClassEnum.getClassEnumByPlayer(player) == ClassEnum.IMMORTAL_REDEMPTION) {
            return true;
        }
        return false;
    }
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (!disableOffHand(event.getPlayer())) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage(ChatColor.RED + "swap hand items is disabled");
    }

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
            }
            if (event.getAction() == InventoryAction.HOTBAR_SWAP)
                if (event.getHotbarButton() == -1) {
                    event.setCancelled(true);
                    player.sendMessage(ChatColor.RED + "offhand swap is disabled");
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
