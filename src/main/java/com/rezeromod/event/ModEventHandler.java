package com.rezeromod.event;

import com.rezeromod.ModConfig;
import com.rezeromod.ai.RemAIClient;
import com.rezeromod.entity.EntityRem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class ModEventHandler {

    @SubscribeEvent
    public void onServerChat(ServerChatEvent event) {
        if (!ModConfig.aiEnabled) return;

        EntityPlayerMP player = event.getPlayer();
        String message = event.getMessage();
        if (player == null || message == null || message.trim().isEmpty()) return;

        double r = ModConfig.chatRadius;
        List<EntityRem> nearby = player.world.getEntitiesWithinAABB(
            EntityRem.class,
            player.getEntityBoundingBox().grow(r, r, r)
        );

        EntityRem closest = null;
        double bestDist = Double.MAX_VALUE;
        for (EntityRem rem : nearby) {
            if (rem.isEntityAlive()) {
                double d = player.getDistanceSq(rem);
                if (d < bestDist) {
                    bestDist = d;
                    closest = rem;
                }
            }
        }

        if (closest != null) {
            RemAIClient.askRemAsync(player, closest, message);
        }
    }
}
