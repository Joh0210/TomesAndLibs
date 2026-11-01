package de.joh.tnl;

import com.mojang.logging.LogUtils;
import de.joh.tnl.api.item.DragonMagicRegistry;
import de.joh.tnl.api.item.IDragonMagicItem;
import de.joh.tnl.networking.ModMessages;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

/**
 * Main class of this mod, and initialization of some elements.
 * @author Joh0210
 */
@Mod(TomesAndLibs.MOD_ID)
public class TomesAndLibs {
    public static final String MOD_ID = "tnl";
    public static TomesAndLibs instance;
    public static final Logger LOGGER = LogUtils.getLogger();

    public TomesAndLibs() {
        instance = this;

        GeckoLib.initialize();

        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();

        eventBus.addListener(this::setup);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event){
        event.enqueueWork(ModMessages::register);

        DragonMagicRegistry.getExternal().forEach((itemId, dragonMagic) -> {
            Item item = ForgeRegistries.ITEMS.getValue(itemId);
            if (item == null || item == Items.AIR) {
                LOGGER.warn("Dragon Magic " + dragonMagic.dragonMagicID() + " was registered for the unknown item " + itemId);
            } else if (item instanceof IDragonMagicItem) {
                LOGGER.warn("Dragon Magic " + dragonMagic.dragonMagicID() + " is ignored, because " + itemId + " has its own Dragon Magic");
            }
        });

        LOGGER.info(MOD_ID + ": init");
    }
}
