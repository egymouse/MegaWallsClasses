package org.ajls.megawallsclasses.skillblock;

import org.ajls.lib.collection.NestedMap;
import org.ajls.lib.collection.TripleHashMap;
import org.ajls.lib.queue.IndexedBinaryHeap;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.MergedLibNotifyTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SkillBlockManager {
    //location, uuid, type, 获取全局heap中的扎啤data
    public static HashMap<Location, AppearData> appearDataMap = new HashMap<>();
    public static HashMap<Location, ActiveData> activeDataMap = new HashMap<>();

    public static TripleHashMap<Location, UUID, SkillBlockType, ActiveData> activeTriMap = new TripleHashMap<>();

    public static AppearData previousAppearData;

    public static void register(Location activeLocation,
                                Location appearLocation,
                                SkillBlockActiveApplier skillBlockActiveApplier,
                                SkillBlockAppearanceApplier skillBlockAppearanceApplier,
                                int offset,
                                Player player,
                                SkillBlockType skillBlockType,
                                int priority) {

        /*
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

         */




        int currentTimestamp = Bukkit.getCurrentTick() + offset;


        ActiveData activeData = activeTriMap.get(activeLocation, player.getUniqueId(), skillBlockType);
        if (activeData == null) {
            activeData = new ActiveData();
            activeData.setLocation(activeLocation);
            activeData.setUuid(player.getUniqueId());
            activeData.setSkillBlockType(skillBlockType);
            activeTriMap.put(activeLocation, player.getUniqueId(), skillBlockType, activeData);
        }
        else {
//            int activePriority = activeData.getPriority();
//            int activeTimestamp = activeData.getInt();
//
//            if (activeData.getPriority() < priority) {
//
//            }
//            else if (activeData.getPriority() == priority) {
//                if (currentTimestamp > activeTimestamp) {
//                    activeData.setInt(currentTimestamp);
//                }
//            }
//            else {
//
//            }
        }
        activeData.add(priority, currentTimestamp, skillBlockActiveApplier);


        AppearData appearData2 = new AppearData();
        appearData2.setOriginalBlockState(appearLocation.getBlock().getState());
        appearData2.setTimestamp(currentTimestamp);
        appearData2.setPriority(priority);
        appearData2.setPreviousAppearData(previousAppearData);
        previousAppearData.setNextAppearData(appearData2);
        if (!appearData2.swap()) {
            previousAppearData = appearData2;
            skillBlockAppearanceApplier.apply(appearLocation.getBlock());
        }





    }

    public static void tick() {
        previousAppearData.tick();
    }


    public static class AppearData {

        public void tick() {
            int currentTick = Bukkit.getCurrentTick();
            BlockState blockState = null;
            AppearData appearData = this;
            while (true) {
                if (currentTick >= appearData.getTimestamp()) {
                    blockState = appearData.getOriginalBlockState();
                    if (appearData.getPreviousAppearData() == null) {
                        break;
                    }
                    appearData = appearData.getPreviousAppearData();;
                }
                else {
                    break;
                }
            }
            if (blockState != null) {
                appearData.setNextAppearData(null);
                SkillBlockManager.previousAppearData = appearData;
                blockState.update(true, false);
            }


        }

        public boolean swap() {
            if (previousAppearData == null) return false;
            if (skillBlockType != previousAppearData.getSkillBlockType()) { return false; }
            if (priority >= previousAppearData.getPriority()) { return false; }






            BlockState blockState1 = previousAppearData.getOriginalBlockState();
            BlockState blockState2 = getOriginalBlockState();
            previousAppearData.setOriginalBlockState(blockState2);
            setOriginalBlockState(blockState1);


            previousAppearData.setNextAppearData(nextAppearData);
            setNextAppearData(previousAppearData);
            previousAppearData = nextAppearData.getPreviousAppearData();
            nextAppearData.setPreviousAppearData(this);

            swap();

            return true;
        }
        public SkillBlockType getSkillBlockType() {
            return skillBlockType;
        }

        public void setSkillBlockType(SkillBlockType skillBlockType) {
            this.skillBlockType = skillBlockType;
        }

        SkillBlockType skillBlockType;
        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }

        int priority;
        AppearData previousAppearData;

        public AppearData getNextAppearData() {
            return nextAppearData;
        }

        public void setNextAppearData(AppearData nextAppearData) {
            this.nextAppearData = nextAppearData;
        }

        public AppearData getPreviousAppearData() {
            return previousAppearData;
        }

        public void setPreviousAppearData(AppearData previousAppearData) {
            this.previousAppearData = previousAppearData;
        }

        AppearData nextAppearData;
        BlockState originalBlockState;

        public int getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(int timestamp) {
            this.timestamp = timestamp;
        }

        int timestamp;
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


        public AppearData() {

        }
    }

    public static Location toBlockLocation(Location location) {
        Location blockLocation = location.toBlockLocation();
        blockLocation.setYaw(0);
        blockLocation.setPitch(0);
        return blockLocation;
    }

    public static void apply(Player player) {
        Location location = player.getLocation();
        Location blockLocation = toBlockLocation(location);
        Map<UUID, Map<SkillBlockType, ActiveData>> map = activeTriMap.get(location);
        for (Map<SkillBlockType, ActiveData> inner : map.values()) {
            for (ActiveData activeData : inner.values()) {
                activeData.apply(player);
            }
        }
    }

    public static class ActiveData   {

        public void apply(Player player) {
            int currentTick = Bukkit.getCurrentTick();
            while (!priorityQueue.isEmpty()) {
                ActiveEntry activeEntry = (ActiveEntry) priorityQueue.get(0);
                if (activeEntry.getInt() <= currentTick) {
                    priorityQueue.pop();
                }
                else {
                    activeEntry.getSkillBlockActiveApplier().apply(player);
                    break;
                }
            }


        }

        public static class ActiveEntry extends MergedLibNotifyTask{
            public SkillBlockActiveApplier getSkillBlockActiveApplier() {
                return skillBlockActiveApplier;
            }

            public void setSkillBlockActiveApplier(SkillBlockActiveApplier skillBlockActiveApplier) {
                this.skillBlockActiveApplier = skillBlockActiveApplier;
            }

            SkillBlockActiveApplier skillBlockActiveApplier;

            public int getPriority() {
                return priority;
            }

            public void setPriority(int priority) {
                this.priority = priority;
            }

            int priority;

            public ActiveData getActiveData() {
                return activeData;
            }

            public void setActiveData(ActiveData activeData) {
                this.activeData = activeData;
            }

            ActiveData activeData;


        }

        public void add(int priority, int timestamp, SkillBlockActiveApplier skillBlockActiveApplier) {
            ActiveEntry activeEntry = new ActiveEntry();
            activeEntry.setPriority(priority);
            activeEntry.setInt(timestamp);
            activeEntry.setSkillBlockActiveApplier(skillBlockActiveApplier);
            activeEntry.setActiveData(this);
            priorityQueue.insert(activeEntry);
            //todo 注册到全局任务清除而不是懒删除
//            LibScheduler.registerTask(activeEntry);
        }


        IndexedIntBinaryHeap<ActiveEntry> priorityQueue = new IndexedIntBinaryHeap();

        Location location;

        public UUID getUuid() {
            return uuid;
        }

        public void setUuid(UUID uuid) {
            this.uuid = uuid;
        }

        public Location getLocation() {
            return location;
        }

        public void setLocation(Location location) {
            this.location = location;
        }

        public SkillBlockType getSkillBlockType() {
            return skillBlockType;
        }

        public void setSkillBlockType(SkillBlockType skillBlockType) {
            this.skillBlockType = skillBlockType;
        }

        UUID uuid;
        SkillBlockType skillBlockType;

    }

}
