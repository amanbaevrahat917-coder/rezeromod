package com.rezeromod.network;

import com.rezeromod.ReZeroMod;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class ModNetwork {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(ReZeroMod.MODID);

    public static void init() {
        INSTANCE.registerMessage(PacketRemAction.Handler.class, PacketRemAction.class, 0, Side.SERVER);
    }
}
