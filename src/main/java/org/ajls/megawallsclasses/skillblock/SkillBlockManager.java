package org.ajls.megawallsclasses.skillblock;

import org.ajls.lib.collection.TripleHashMap;
import org.ajls.lib.index.IndexedC;
import org.ajls.lib.integer.Int;
import org.ajls.lib.queue.IndexedIntBinaryHeap;
import org.ajls.lib.queue.IndexedIntI;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.MergedLibNotifyTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import java.util.*;

public class SkillBlockManager {
    //location, uuid, type, 获取全局heap中的扎啤data
    public static TripleHashMap<Location, UUID, SkillBlockType, ActiveData> activeTriMap = new TripleHashMap<>();
    public static HashMap<Location, AppearDataBig> appearMap = new HashMap<Location, AppearDataBig>();
    public static TripleHashMap<UUID, SkillBlockType, Integer, HashSet<AppearData>> appearPlayerBasedMap = new TripleHashMap<>();

    public static void addAppearPlayerBasedMap(UUID uuid, SkillBlockType skillBlockType, Integer integer, AppearData appearData) {
        HashSet<AppearData> hashSet = appearPlayerBasedMap.get(uuid, skillBlockType, integer);
        if (hashSet == null) {
            hashSet = new HashSet<>();
            appearPlayerBasedMap.put(uuid, skillBlockType, integer, hashSet);
        }
        hashSet.add(appearData);
    }

    public static void removeAppearPlayerBasedMap(UUID uuid, SkillBlockType skillBlockType, Integer integer, AppearData appearData) {
        HashSet<AppearData> hashSet = appearPlayerBasedMap.get(uuid, skillBlockType, integer);
        if (hashSet != null) {
            hashSet.remove(appearData);
            if (hashSet.isEmpty()) {
                appearPlayerBasedMap.remove(uuid, skillBlockType, integer);
            }
        }
    }

    //todo 加入null适配 比如只有主动没有方块的，和只有方块没有主动的


    public static void register(Location activeLocation,
                                Location appearLocation,
                                SkillBlockActiveApplier skillBlockActiveApplier,
                                SkillBlockAppearanceApplier skillBlockAppearanceApplier,
                                int offset,
                                Player player,
                                SkillBlockType skillBlockType,
                                int priority) {
        activeLocation = toBlockLocation(activeLocation);
        appearLocation = toBlockLocation(appearLocation);

        Block appearBlock = appearLocation.getBlock();

        int currentTimestamp = Bukkit.getCurrentTick() + offset;


        ActiveData activeData = activeTriMap.get(activeLocation, player.getUniqueId(), skillBlockType);
        if (activeData == null) {
            activeData = new ActiveData();
            activeData.setLocation(activeLocation);
            activeData.setUuid(player.getUniqueId());
            activeData.setSkillBlockType(skillBlockType);
            activeTriMap.put(activeLocation, player.getUniqueId(), skillBlockType, activeData);
        }


        ActiveData.ActiveEntry activeEntry = activeData.add(priority, currentTimestamp, skillBlockActiveApplier);


        AppearDataBig appearDataBig = appearMap.get(appearLocation);
        if (appearDataBig == null) {
            appearDataBig = new AppearDataBig();
            appearDataBig.setLocation(appearLocation);
            appearMap.put(appearLocation, appearDataBig);
            LibScheduler.registerTask(appearDataBig);
        }
        appearDataBig.add(appearBlock, currentTimestamp, priority, skillBlockAppearanceApplier, activeEntry);

    }

    public static void cancelAll(Location location) {
        if (appearMap.containsKey(location)) {
            appearMap.get(location).cancelAll();
        }
    }

    public static void cancelAll(UUID uuid, SkillBlockType skillBlockType, Integer priority) {
        HashSet<AppearData> appearDataSet = appearPlayerBasedMap.remove(uuid, skillBlockType, priority);
        if (appearDataSet != null) {
            for (AppearData appearData : appearDataSet) {
                appearData.cancel();
            }
        }
    }

    public static class AppearDataBig extends MergedLibNotifyTask{

//        public static void recoverBlockState(BlockState blockState) {
//
//        }
        AppearDataBig() {

        }
        @Override
        public void run() {
            int currentTick = Bukkit.getCurrentTick();
            BlockState blockState = null;
            AppearData appearData = lastAppearData;
            while (appearData != null) {
                if (currentTick >= appearData.getTimestamp()) {
                    blockState = appearData.getOriginalBlockState();
                    appearData.cancelWithoutUpdate();  //其实在activeData那里也过期了，没必要那么紧急
                    appearData = appearData.getPreviousAppearData();;
                }
                else {
                    break;
                }
            }
            if (blockState != null) {
                blockState.update(true, false);

                if (appearData != null) {
                    appearData.setNextAppearData(null);
                }
                setLastAppearData(appearData);
            }
        }

        @Override
        public int getInt() {
            if (lastAppearData != null) {
                return lastAppearData.getTimestamp();
            }
            else {
                return -1;
            }

        }

        @Override
        public void cancel() {
            super.cancel();
            appearMap.remove(location);
        }

        Location location;
        public Location getLocation() {
            return location;
        }
        public void setLocation(Location location) {
            this.location = location;
        }


        public AppearData getLastAppearData() {
            return lastAppearData;
        }

        public void setLastAppearData(AppearData lastAppearData) {
            this.lastAppearData = lastAppearData;
            if (lastAppearData != null) {
                notifyHeap();
            }
            else {
                cancel();
            }
        }

        public AppearData lastAppearData;
        public void add(Block block, int timeStamp, int priority, SkillBlockAppearanceApplier skillBlockAppearanceApplier, ActiveData.ActiveEntry activeEntry) {
            AppearData appearData2 = new AppearData();
            appearData2.setOriginalBlockState(block.getState());
            appearData2.setTimestamp(timeStamp);
            appearData2.setPriority(priority);
            appearData2.setPreviousAppearData(lastAppearData);
            appearData2.setActiveEntry(activeEntry);
            appearData2.setAppearDataBig(this);
            addAppearPlayerBasedMap(appearData2.getUUID(), appearData2.getSkillBlockType(), appearData2.getPriority(), appearData2);
            if (lastAppearData != null) {
                lastAppearData.setNextAppearData(appearData2);
            }
            if (!appearData2.swap()) {
                setLastAppearData(appearData2);
                skillBlockAppearanceApplier.apply(block);
            }
        }


        public void cancelAll() {
            if (lastAppearData == null) {
                throw new RuntimeException("lastAppearData不应该是null");
            }

            BlockState originalBlockState = null;
            while (lastAppearData != null) {
                originalBlockState = lastAppearData.cancelWithoutUpdate();
                lastAppearData = lastAppearData.getPreviousAppearData();
            }
            originalBlockState.update(true, true);
            cancel();
        }

    }




    public static class AppearData {

        ActiveData.ActiveEntry activeEntry;
        public ActiveData.ActiveEntry getActiveEntry() {
            return activeEntry;
        }
        public void setActiveEntry(ActiveData.ActiveEntry activeEntry) {
            this.activeEntry = activeEntry;
        }

        AppearDataBig appearDataBig;
        public AppearDataBig getAppearDataBig() {
            return appearDataBig;
        }
        public void setAppearDataBig(AppearDataBig appearDataBig) {
            this.appearDataBig = appearDataBig;
        }




        int priority;
        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }

        AppearData previousAppearData;
        AppearData nextAppearData;
        public AppearData getPreviousAppearData() {
            return previousAppearData;
        }
        public void setPreviousAppearData(AppearData previousAppearData) {
            this.previousAppearData = previousAppearData;
        }
        public AppearData getNextAppearData() {
            return nextAppearData;
        }
        public void setNextAppearData(AppearData nextAppearData) {
            this.nextAppearData = nextAppearData;
        }


        BlockState originalBlockState;
        public BlockState getOriginalBlockState() {
            return originalBlockState;
        }
        public void setOriginalBlockState(BlockState originalBlockState) {
            this.originalBlockState = originalBlockState;
        }

        int timestamp;
        //todo 可以优化掉，只要activeData不要懒删除，方块被破坏也要调用appearData去除
        //todo 直接让appear来主导最好了，appear锁定active然后直接再见
        public int getTimestamp() {
            return timestamp;
        }
        public void setTimestamp(int timestamp) {
            this.timestamp = timestamp;
        }


        public UUID getUUID() {
            return activeEntry.getActiveData().getUuid();
        }

        public Location getLocation(){
            return appearDataBig.getLocation();
        }

        public SkillBlockType getSkillBlockType() {
            return activeEntry.getActiveData().getSkillBlockType();
        }






        public boolean swap() {
            if (previousAppearData == null) return false;
            if (getSkillBlockType() != previousAppearData.getSkillBlockType()) { return false; }
            if (priority > previousAppearData.getPriority()) { return false; }
            else if (priority == previousAppearData.getPriority()) {  // 如果是同类型同优先级直接合并
                previousAppearData.setNextAppearData(null);
                if (previousAppearData.getTimestamp() < getTimestamp()) {
                    previousAppearData.setTimestamp(getTimestamp());
                }
                this.cancelWithoutUpdate();
                return false;
            }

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

        public void cancel() {
            if (nextAppearData != null) {
                nextAppearData.setOriginalBlockState(originalBlockState);
                nextAppearData.setPreviousAppearData(previousAppearData);
            }
            else {
                //这个就是最后的了
                appearDataBig.setLastAppearData(previousAppearData);

                if (originalBlockState != null) {
                    originalBlockState.update(true, false);

                }
            }

            if (previousAppearData != null) {
                previousAppearData.setNextAppearData(nextAppearData);
            }


            cancelWithoutUpdate();
        }

        public void cancelWithoutBlockRecover() {

        }

        public BlockState cancelWithoutUpdate() {
            Location location = activeEntry.getActiveData().getLocation();
            UUID uuid = activeEntry.getActiveData().getUuid();
            SkillBlockType skillBlockType = activeEntry.getActiveData().getSkillBlockType();
            ActiveData activeData = activeTriMap.remove(location, uuid, skillBlockType);
            if (activeData != null) {
                activeData.remove(activeEntry.getIndex());
            }
            removeAppearPlayerBasedMap(uuid, skillBlockType, getPriority(), this);
//            Bukkit.broadcastMessage(getLocation() + " " + getUUID() + " " + getSkillBlockType() + "在显示被取消");
            return originalBlockState;
        }


    }

    public static Location toBlockLocation(Location location) {
        if (location == null) return null;
        Location blockLocation = location.toBlockLocation();
        blockLocation.setYaw(0);
        blockLocation.setPitch(0);
        return blockLocation;
    }

    public static void apply(Player player) {
        Location location = player.getLocation();
        Location blockLocation = toBlockLocation(location);
        Map<UUID, Map<SkillBlockType, ActiveData>> map = activeTriMap.get(blockLocation);
        if (map != null) {
            for (Map<SkillBlockType, ActiveData> inner : map.values()) {
                for (ActiveData activeData : inner.values()) {
                    activeData.apply(player);
                }
            }
        }
    }

    public static class ActiveData   {

        public void apply(Player player) {
            int currentTick = Bukkit.getCurrentTick();
            while (!priorityQueue.isEmpty()) {
                ActiveEntry activeEntry = priorityQueue.get(0);
                if (activeEntry.getTimestamp() <= currentTick) {
                    priorityQueue.pop();
//                    Bukkit.broadcastMessage(getLocation() + " " + getUuid() + " " + getSkillBlockType() + "在主动被取消");
                }
                else {
                    activeEntry.getSkillBlockActiveApplier().apply(player);
                    break;
                }
            }
            if (priorityQueue.isEmpty()) {
                activeTriMap.remove(getLocation(), getUuid(), getSkillBlockType());
            }


        }

        public ActiveEntry add(int priority, int timestamp, SkillBlockActiveApplier skillBlockActiveApplier) {
            ActiveEntry activeEntry = new ActiveEntry();
            activeEntry.setPriority(priority);
            activeEntry.setSkillBlockActiveApplier(skillBlockActiveApplier);
            activeEntry.setTimestamp(timestamp);
            activeEntry.setActiveData(this);
            priorityQueue.insert(activeEntry);
            return activeEntry;
            //todo 注册到全局任务清除而不是懒删除
//            LibScheduler.registerTask(activeEntry);
        }


        IndexedIntBinaryHeap<ActiveEntry> priorityQueue = new IndexedIntBinaryHeap<>();

        public void remove(int index) {
            priorityQueue.remove(index);
        }
        Location location;
        public Location getLocation() {
            return location;
        }
        public void setLocation(Location location) {
            this.location = location;
        }


        UUID uuid;
        public UUID getUuid() {
            return uuid;
        }
        public void setUuid(UUID uuid) {
            this.uuid = uuid;
        }


        SkillBlockType skillBlockType;
        public SkillBlockType getSkillBlockType() {
            return skillBlockType;
        }
        public void setSkillBlockType(SkillBlockType skillBlockType) {
            this.skillBlockType = skillBlockType;
        }


        public static class ActiveEntry extends IndexedC implements IndexedIntI {
            public SkillBlockActiveApplier getSkillBlockActiveApplier() {
                return skillBlockActiveApplier;
            }

            public void setSkillBlockActiveApplier(SkillBlockActiveApplier skillBlockActiveApplier) {
                this.skillBlockActiveApplier = skillBlockActiveApplier;
            }

            SkillBlockActiveApplier skillBlockActiveApplier;




            ActiveData activeData;
            public ActiveData getActiveData() {
                return activeData;
            }
            public void setActiveData(ActiveData activeData) {
                this.activeData = activeData;
            }


            int priority;
            public int getPriority() {
                return priority;
            }
            public void setPriority(int priority) {
                this.priority = priority;
            }
            @Override
            public int getInt() {
                return priority;
            }
            @Override
            public void setInt(int intValue) {
                this.priority = intValue;
            }

            int timestamp = -1;
            public int getTimestamp() {
                return timestamp;
            }
            public void setTimestamp(int timestamp) {
                this.timestamp = timestamp;
            }
        }

    }

}
