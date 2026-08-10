package de.joh.tnl.event;

import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.api.event.DragonMagicChangeEvent;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

/**
 * These event handlers take care of processing events which are on the server and client. (No damage events)
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 */
@Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonEventHandler {
    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event){
        LivingEntity entity = event.getEntity();
        if(entity != null && event.getSlot().getType() == EquipmentSlot.Type.ARMOR){
            Item fromItem = event.getFrom().getItem();
            Item toItem = event.getTo().getItem();

            if(entity instanceof Player player){
                if(fromItem instanceof IDragonMagicItem){
                    ((IDragonMagicItem)fromItem).onDMDiscard(event.getFrom(), player);
                }

                if(toItem instanceof IDragonMagicItem && ((IDragonMagicItem)toItem).hasDragonMagic(player)){
                    ((IDragonMagicItem)toItem).onDMEquip(event.getTo(), player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingEquipmentChange(CurioChangeEvent event){
        LivingEntity entity = event.getEntity();
        if(entity != null){
            Item fromItem = event.getFrom().getItem();
            Item toItem = event.getTo().getItem();

            if(entity instanceof Player player){
                if(fromItem instanceof IDragonMagicItem){
                    ((IDragonMagicItem)fromItem).onDMDiscard(event.getFrom(), player);
                }

                if(toItem instanceof IDragonMagicItem && ((IDragonMagicItem)toItem).hasDragonMagic(player)){
                    ((IDragonMagicItem)toItem).onDMEquip(event.getTo(), player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onDragonMagicChangeEvent(DragonMagicChangeEvent event) {
        Player player = event.getEntity();

        CuriosApi.getCuriosInventory(player).ifPresent(curiosProvider -> curiosProvider.getCurios().forEach((identifier, stackHandler) -> {
            for (int k = 0; k < stackHandler.getSlots(); k++) {
                ItemStack stack = stackHandler.getStacks().getStackInSlot(k);
                if (stack.getItem() instanceof IDragonMagicItem dragonMagicItem) {
                    if (event.enabling) {
                        dragonMagicItem.onDMEquip(stack, player);
                    } else {
                        dragonMagicItem.onDMDiscard(stack, player);
                    }
                }
            }
        }));

        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof IDragonMagicItem dragonMagicItem) {
                if (event.enabling) {
                    dragonMagicItem.onDMEquip(stack, player);
                } else {
                    dragonMagicItem.onDMDiscard(stack, player);
                }
            }
        }
    }
}
