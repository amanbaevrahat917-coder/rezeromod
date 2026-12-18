package com.rezeromod.proxy;

import com.rezeromod.client.ClientEvents;
import com.rezeromod.client.gui.GuiRemInteract;
import com.rezeromod.client.render.RenderRem;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(EntityRem.class, RenderRem::new);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    @Override
    public void openRemGui(EntityRem rem) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiRemInteract(rem));
    }
}
