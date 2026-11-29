package org.ajls.megawallsclasses.inventory.key;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ItemKind implements ItemKindI{


    private final String id;


    public static String getIDFromItemStack(ItemStack itemStack){
        if(itemStack == null){
            Bukkit.broadcastMessage(ChatColor.RED + "Invalid item stack! in getIDFromItemStack");
            return null;
        }
        Material material = itemStack.getType();
        return material.name();
    }

    public ItemKind(String id) {
        this.id = id;
        ItemKindE.put(id, this);
    }

    @Override
    public String toString() {
        return this.id;
    }

    @Override
    public String id() {
        return this.id;
    }
}
