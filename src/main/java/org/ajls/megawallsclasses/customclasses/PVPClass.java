package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;

public class PVPClass extends AbstractCustomClass{


    @Override
    public void initializeClassItems() {
        addClassItem(ItemKindE.MOLE_PIE, ClassItemFactory::molePie);
        addClassItem(ItemKindE.MOLE_BEEF, ClassItemFactory::moleBeef);
    }
}
