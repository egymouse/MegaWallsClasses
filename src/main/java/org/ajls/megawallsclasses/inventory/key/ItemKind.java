package org.ajls.megawallsclasses.inventory.key;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;

import java.util.Locale;

public class ItemKind implements ItemKindI{


    private final String id;


    public static ItemKindI getItemKindFromID(String id) {
        if (ItemKindE.getByIDMap().containsKey(id)) {
            return ItemKindE.fromId(id);
        }
        return new ItemKind(id);
    }

    public static ItemKindI getItemKindFromItemStack(ItemStack itemStack) {  //这里给I是因为有可能查询到ItemKindE重复的，那没办法，明明都有特殊了还要搞一般
        String id = getIDFromItemStack(itemStack);
        if (ItemKindE.getByIDMap().containsKey(id)) {
            return ItemKindE.fromId(id);
        }
        return new ItemKind(id);
    }

    public static String getIDFromItemStack(ItemStack itemStack){
        if(itemStack == null){
            Bukkit.broadcastMessage(ChatColor.RED + "Invalid item stack! in getIDFromItemStack");
            return null;
        }
        Material material = itemStack.getType();
        String id = material.name();
        return id.toLowerCase(Locale.ENGLISH);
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
