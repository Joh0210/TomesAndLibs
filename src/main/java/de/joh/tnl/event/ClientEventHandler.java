package de.joh.tnl.event;


import de.joh.tnl.TomesAndLibs;
import de.joh.tnl.api.item.CurioFamilies;
import de.joh.tnl.api.item.DragonMagicRegistry;
import de.joh.tnl.api.item.IDragonMagicItem;
import de.joh.tnl.api.item.ScrollableItem;
import de.joh.tnl.client.DragonMagicGlintModel;
import de.joh.tnl.networking.ModMessages;
import de.joh.tnl.networking.packet.IncrementWeatherC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * These event handlers take care of processing events which are on client side only.
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 */
public class ClientEventHandler {
    @Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents{
        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event){
            if (Minecraft.getInstance().player != null
                    && Minecraft.getInstance().player.getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof ScrollableItem staff
                    && Minecraft.getInstance().player.isShiftKeyDown())
            {
                ModMessages.sendToServer(new IncrementWeatherC2SPacket(event.getScrollDelta() < 0));
                staff.incrementIterator(Minecraft.getInstance().player.getItemBySlot(EquipmentSlot.MAINHAND), event.getScrollDelta() < 0, Minecraft.getInstance().player);
                event.setCanceled(true);
            }
        }

        /**
         * Adds the Dragon Magic line to items of other mods, below the name like
         * {@link de.joh.tnl.api.item.BaseDragonMagicItem} does it for its own items.
         */
        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event){
            ItemStack stack = event.getItemStack();
            if (stack.getItem() instanceof IDragonMagicItem) {
                return;
            }

            IDragonMagicItem dragonMagic = DragonMagicRegistry.get(stack);
            if (dragonMagic != null) {
                List<Component> lines = new ArrayList<>();
                dragonMagic.tooltipAddition(lines);
                event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
            }
        }

        /**
         * Tells the player which curios cannot be worn together.
         * @see CurioFamilies
         */
        @SubscribeEvent
        public static void onCurioFamilyTooltip(ItemTooltipEvent event){
            CurioFamilies.appendTooltip(event.getItemStack(), event.getToolTip());
        }
    }

    @Mod.EventBusSubscriber(modid = TomesAndLibs.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModEvents{
        /**
         * Wraps the item models of items of other mods with Dragon Magic, so they get the enchantment glint while the
         * Dragon Magic is active.
         */
        @SubscribeEvent
        public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event){
            DragonMagicRegistry.getExternal().forEach((itemId, dragonMagic) -> {
                ModelResourceLocation location = new ModelResourceLocation(itemId, "inventory");
                BakedModel model = event.getModels().get(location);
                if (model == null) {
                    TomesAndLibs.LOGGER.warn("No item model found for " + itemId + ", it gets no Dragon Magic glint");
                } else {
                    event.getModels().put(location, new DragonMagicGlintModel(model, dragonMagic));
                }
            });
        }
    }
}
