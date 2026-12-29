package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.inventory.key.ItemKindI;
import org.bukkit.inventory.ItemStack;

public class NoneClass extends AbstractCustomClass {

    @Override
    public void injectDefaultInventoryLayout(ItemKindI itemKIndI, ItemStack itemStack, int... indexes) {
        if (indexes != null && indexes.length > 0) {
            for (int i = 0; i < indexes.length; i++) {
                defaultInventoryLayout.setSlot(indexes[i], itemKIndI, itemStack.getAmount());
            }
        }
        else {
            //say 有bug
            int freeSlot = findFirstFreeSlot(defaultInventoryLayout);
            defaultInventoryLayout.setSlot(freeSlot, itemKIndI, itemStack.getAmount());
        }
    }
}
