package org.ajls.megawallsclasses.inventory.layout;

import org.ajls.megawallsclasses.inventory.key.ItemCount;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.ajls.megawallsclasses.inventory.key.ItemKindI;
import org.ajls.megawallsclasses.inventory.key.LayoutKey;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class InventoryLayout {

    private final Map<Integer, ItemCount> slots = new HashMap<>();

    public InventoryLayout() {
    }

    public InventoryLayout(InventoryLayout other) {
        this.slots.putAll(other.slots);
    }

    public void setSlot(LayoutKey key, int slot) {
        setSlot(slot, key.kind(), -1);
    }


    public void setSlot(int slot, ItemKindI itemKindI, int count) {
        setSlot(slot, new ItemCount(itemKindI, count));
    }

    public void setSlot(int slot, ItemCount itemCount) {
        if (slot < 0 || slot >= 36) {
            throw new IllegalArgumentException("slot must be 0-35: " + slot);
        }
        slots.put(slot, itemCount);
    }

    public void setSlot(int slot, ItemKindE itemKindE) {
        setSlot(slot, itemKindE, -1);
    }

    public void removeSlot(int slot) {
        slots.remove(slot);
    }

    public ItemCount getSlot(int slot) {
        return slots.get(slot);
    }

    public Map<Integer, ItemCount> asMap() {
        return Collections.unmodifiableMap(slots);
    }

    public Map<Integer, ItemCount> getMap() {
        return slots;
    }

    public InventoryLayout copy() {
        return new InventoryLayout(this);
    }
}
