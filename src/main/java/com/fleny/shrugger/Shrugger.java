package com.fleny.shrugger;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Shrugger.MODID)
public class Shrugger {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "shrugger";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public Shrugger(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        Config.ARGUMENT_TYPES.register(modEventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Shrugs for all");

        event.enqueueWork(() -> {
            ArgumentTypeInfos.registerByClass(MessageArgument.class, Config.MESSAGE_ARGUMENT.value());
        });
    }

    @SubscribeEvent
    public void onCommandsRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(ShrugCommand.command);
    }
}
