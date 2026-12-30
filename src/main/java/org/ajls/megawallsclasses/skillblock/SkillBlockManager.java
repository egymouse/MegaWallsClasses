package org.ajls.megawallsclasses.skillblock;

import org.ajls.lib.collection.NestedMap;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class SkillBlockManager {
    public static HashMap<Location, AppearData> appearDataMap = new HashMap<>();
    public static HashMap<Location, ActiveData> activeDataMap = new HashMap<>();

    public static void register(Location activeLocation,
                                Location appearLocation,
                                SkillBlockApplier skillBlockApplier,
                                Player player,
                                SkillBlockType skillBlockType,
                                int priority) {

        Block appearBlock = activeLocation.getBlock();
        AppearData appearData;
        if (!appearDataMap.containsKey(appearLocation)) {
            BlockState blockState = appearBlock.getState();
            appearData = new AppearData();
            appearData.setOriginalBlockState(blockState);
            appearDataMap.put(appearLocation, appearData);
        }
        else {
            appearData = appearDataMap.get(appearLocation);
        }


        boolean success = appearData.add(appearBlock, skillBlockApplier, player, skillBlockType, priority);
//        if (success) {
//            skillBlockApplier.applyBlock(appearBlock);
//        }








    }


    public static class AppearData {
        NestedMap<UUID, SkillBlockType, Integer> playerTypePriorityMap = new NestedMap<>();

        public boolean add(Block block, SkillBlockApplier skillBlockApplier, Player player, SkillBlockType skillBlockType, int priority) {
            UUID playerUUID = player.getUniqueId();
            Integer oldPriority = playerTypePriorityMap.get(playerUUID, skillBlockType);
            if (oldPriority == null || oldPriority < priority) {
                playerTypePriorityMap.put(playerUUID, skillBlockType, priority);
                skillBlockApplier.applyBlock(block);
                BlockState newState = block.getState();
                return true;
            }
            return false;

        }




        public BlockState getOriginalBlockState() {
            return originalBlockState;
        }

        public void setOriginalBlockState(BlockState originalBlockState) {
            this.originalBlockState = originalBlockState;
        }

        BlockState originalBlockState;
        public AppearData() {

        }
    }

    public static class ActiveData {


    }
}
