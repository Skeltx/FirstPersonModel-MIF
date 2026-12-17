package dev.tr7zw.firstperson.modsupport;

import dev.tr7zw.firstperson.api.*;
import dev.tr7zw.firstperson.versionless.*;
import dev.tr7zw.transition.loader.*;
import lombok.experimental.*;
import net.minecraftforge.common.MinecraftForge;

@UtilityClass
public class ModSupportLoader {

    public static void loadSupport() {
        try {
            if (ModLoaderUtil.isModLoaded("freecam")) {
                FirstPersonAPI.registerPlayerHandler(new FreecamSupport());
                FirstPersonBase.LOGGER.info("Freecam support loaded.");
            }
            if (ModLoaderUtil.isModLoaded("parcool")) {
                ParCoolCompat.enable();
                FirstPersonAPI.registerPlayerHandler(new ParCoolOffsetHandler());
                MinecraftForge.EVENT_BUS.addListener(ParCoolCameraHandler::onSetupCamera);
                FirstPersonBase.LOGGER.info("ParCool support loaded.");
            }
        } catch (Throwable ex) {
            FirstPersonBase.LOGGER.warn("Error during initialization of mod support.", ex);
        }
    }

}
