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
    public static TripleHashMap<Location, UUID, SkillBlockType, ActiveData> activeTriMap = new TripleHashMap<>();
    public static HashMap<Location, AppearDataBig> appearMap = new HashMap<Location, AppearDataBig>();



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
            activeTriMap.put(activeLocation, player.getUniqueId(), skillBlockType, activeData);
        }


        activeData.add(player.getUniqueId(), skillBlockType, priority, currentTimestamp, skillBlockActiveApplier);


        AppearDataBig appearDataBig = appearMap.get(appearLocation);
        if (appearDataBig == null) {
            appearDataBig = new AppearDataBig();
            appearDataBig.setLocation(activeLocation);
            appearMap.put(appearLocation, appearDataBig);
            LibScheduler.registerTask(appearDataBig);
        }
        appearDataBig.add(appearBlock, currentTimestamp, priority, skillBlockAppearanceApplier);







    }

    public static class AppearDataBig extends MergedLibNotifyTask{

        AppearDataBig() {

        }
        @Override
        public void run() {
            int currentTick = Bukkit.getCurrentTick();
            BlockState blockState = null;
            AppearData appearData = previousAppearData;
            while (appearData != null) {
                if (currentTick >= appearData.getTimestamp()) {
                    blockState = appearData.getOriginalBlockState();
                    appearData = appearData.getPreviousAppearData();;
                }
                else {
                    break;
                }
            }
            if (blockState != null) {
                blockState.update(true, false);
                previousAppearData = appearData;

                if (appearData != null) {
                    appearData.setNextAppearData(null);
                }
                else {
                    cancel();
                }

            }
        }

        @Override
        public int getInt() {
            if (previousAppearData != null) {
                return previousAppearData.getTimestamp();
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



        public AppearData previousAppearData;
        public void add(Block block, int timeStamp, int priority, SkillBlockAppearanceApplier skillBlockAppearanceApplier) {
            AppearData appearData2 = new AppearData();
            appearData2.setOriginalBlockState(block.getState());
            appearData2.setTimestamp(timeStamp);
            appearData2.setPriority(priority);
            appearData2.setPreviousAppearData(previousAppearData);
            if (previousAppearData != null) {
                previousAppearData.setNextAppearData(appearData2);
            }
            if (!appearData2.swap()) {
                previousAppearData = appearData2;
                skillBlockAppearanceApplier.apply(block);
                notifyHeap();
            }

        }

    }




    public static class AppearData {

        SkillBlockType skillBlockType;
        public SkillBlockType getSkillBlockType() {
            return skillBlockType;
        }
        public void setSkillBlockType(SkillBlockType skillBlockType) {
            this.skillBlockType = skillBlockType;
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
        if (map != null) {
            for (Map<SkillBlockType, ActiveData> inner : map.values()) {
                for (ActiveData activeData : inner.values()) {
                    activeData.apply(player);
                }
            }
        }
    }

    public static class ActiveData   {
        public NestedMap<UUID, SkillBlockType, IndexedIntBinaryHeap<ActiveEntry>> queues = new NestedMap<>();


        public void apply(Player player) {
            int currentTick = Bukkit.getCurrentTick();

            for (UUID uuid : queues.keySet()) {
                Map<SkillBlockType, IndexedIntBinaryHeap<ActiveEntry>> inner = queues.inner(uuid);
                for (IndexedIntBinaryHeap<ActiveEntry> priorityQueue : inner.values()) {
                    while (!priorityQueue.isEmpty()) {
                        ActiveEntry activeEntry = priorityQueue.get(0);
                        if (activeEntry.getInt() <= currentTick) {
                            priorityQueue.pop();//todo 内存泄露 怎么安全把priorityQueue从nestedmap中移除啊
                        }
                        else {
                            activeEntry.getSkillBlockActiveApplier().apply(player);
                            break;
                        }
                    }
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

        public void add(UUID uuid, SkillBlockType skillBlockType, int priority, int timestamp, SkillBlockActiveApplier skillBlockActiveApplier) {
            IndexedIntBinaryHeap<ActiveEntry> priorityQueue = queues.get(uuid, skillBlockType);
            if (priorityQueue == null) {
                priorityQueue = new IndexedIntBinaryHeap<>();
                queues.put(uuid, skillBlockType, priorityQueue);
            }
            ActiveEntry activeEntry = new ActiveEntry();
            activeEntry.setPriority(priority);
            activeEntry.setInt(timestamp);
            activeEntry.setSkillBlockActiveApplier(skillBlockActiveApplier);
            activeEntry.setActiveData(this);
            priorityQueue.insert(activeEntry);
            //todo 注册到全局任务清除而不是懒删除
//            LibScheduler.registerTask(activeEntry);
        }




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


        UUID uuid;

    }

}
