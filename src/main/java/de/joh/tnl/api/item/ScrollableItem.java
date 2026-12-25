package de.joh.tnl.api.item;

import de.joh.tnl.init.DataComponentInit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/**
 * Allows the user to Change the Weather
 * <br>Is a Relict
 * @author Joh0210
 */
public interface ScrollableItem {
    int getIteratorSize(Player player);

    default int incrementIterator(ItemStack stack, boolean inverted, Player player){
        if(!player.level().isClientSide()){
            int iterator = adjustWildMagicIterator(getIterator(stack) + (inverted ? -1 : +1), player);
            stack.set(DataComponentInit.ITERATOR, iterator);
            return iterator;
        }
        return 0;
    }

    default int getIterator(ItemStack stack){
        return stack.getOrDefault(DataComponentInit.ITERATOR, 0);
    }

    default int adjustWildMagicIterator(int iterator, Player player){
        int iteratorSize = getIteratorSize(player);
        if(iteratorSize <= 0){
            return 0;
        }
        else {
            while (iterator < 0){
                iterator += iteratorSize;
            }

            return iterator % iteratorSize;
        }
    }
}
