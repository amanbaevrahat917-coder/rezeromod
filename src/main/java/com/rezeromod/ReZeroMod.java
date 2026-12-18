package com.rezeromod;

import com.rezeromod.command.CommandRem;
import com.rezeromod.entity.EntityRem;
import com.rezeromod.event.ModEventHandler;
import com.rezeromod.network.ModNetwork;
import com.rezeromod.proxy.CommonProxy;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = ReZeroMod.MODID, name = ReZeroMod.NAME, version = ReZeroMod.VERSION)
public class ReZeroMod {
    public static final String MODID = "rezeromod";
    public static final String NAME = "Re:Zero Rem Mod";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static ReZeroMod instance;

    @SidedProxy(
        clientSide = "com.rezeromod.proxy.ClientProxy",
        serverSide = "com.rezeromod.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.init(event.getSuggestedConfigurationFile());
        ModNetwork.init();

        EntityRegistry.registerModEntity(
            new ResourceLocation(MODID, "rem"),
            EntityRem.class,
            "rem",
            1,
            instance,
            64,
            1,
            true,
            0x7EC8E3,
            0xFFFFFF
        );

        MinecraftForge.EVENT_BUS.register(new ModEventHandler());
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandRem());
    }
}
