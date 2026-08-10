package de.joh.tnl;

import com.mna.api.guidebook.RegisterGuidebooksEvent;
import com.mojang.logging.LogUtils;
import de.joh.tnl.networking.ModMessages;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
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

        LOGGER.info(MOD_ID + ": init");
    }

    /**
     * Registration of the ingame guide. Called by the game itself.
     */
    @SubscribeEvent
    public void onRegisterGuidebooks(final RegisterGuidebooksEvent event) {
        event.getRegistry().addGuidebookPath(RLoc.create("guide"));
        // event.getRegistry().registerGuidebookCategory("dmnr_armorupgrades", RLoc.create("upgrade_seal_angel_flight"));
    }
}
