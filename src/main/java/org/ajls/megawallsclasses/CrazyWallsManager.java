package org.ajls.megawallsclasses;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public class CrazyWallsManager {


    public static World getOverworld() {
        return Bukkit.getWorld("world");
    }
    public static int minY = 21;
    public static int maxY = 38;
    public static int maxBarrierY = 319;
    public static int offset = 31;
    public static int minHorizontal = -2*offset+1;
    public static int maxHorizontal = 2*offset-1;
    public static int borderHorizontal = 2*offset;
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

    public static void fillBarrier() {
        World world = getOverworld();
        for (int i =-1; i <= 1; i+=2) {
            int layer = i*borderHorizontal;
            for (int horizontal = -borderHorizontal; horizontal <= borderHorizontal; horizontal++) {
                for (int y = minY; y <= maxBarrierY; y++) {
                    Block block1 = world.getBlockAt(layer, y ,horizontal);
                    Block block2 = world.getBlockAt(horizontal, y, layer);

                    if (block1.getType() == Material.AIR || block2.getType() == Material.BARRIER) {
                        block1.setType(Material.BARRIER);
                    }
                    else {
                        block1.setType(Material.BEDROCK);
                    }

                    if (block2.getType() == Material.AIR || block2.getType() == Material.BARRIER) {
                        block2.setType(Material.BARRIER);
                    }
                    else {
                        block2.setType(Material.BEDROCK);
                    }
                }
            }
        }
    }
}
