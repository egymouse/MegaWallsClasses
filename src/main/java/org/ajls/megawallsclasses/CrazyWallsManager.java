package org.ajls.megawallsclasses;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public class CrazyWallsManager {


    public static World getOverworld() {
        return Bukkit.getWorld("world");
    }
    public static int minY = 21;
    public static int maxY = 38;
    public static int offset = 31;
    public static int minHorizontal = -2*offset+1;
    public static int maxHorizontal = 2*offset-1;
    public static void fillAir() {
        World world = getOverworld();
        for (int i =-1; i <= 1; i++) {
            int layer = i*offset;
            for (int horizontal = minHorizontal; horizontal <= maxHorizontal; horizontal++) {
                for (int y = minY; y <= maxY; y++) {
                    world.getBlockAt(layer, y ,horizontal).setType(Material.AIR);
                    world.getBlockAt(horizontal, y, layer ).setType(Material.AIR);
                }
            }
        }

    }
}
