package com.rezeromod.event;

import com.rezeromod.entity.EntityRem;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class ModEventHandler {

    @SubscribeEvent
    public void onPlayerSleep(PlayerSleepInBedEvent event) {
        if (event.getEntityPlayer().world.isRemote) return;
        List<EntityRem> list = event.getEntityPlayer().world.getEntitiesWithinAABB(
            EntityRem.class,
            event.getEntityPlayer().getEntityBoundingBox().grow(16.0D)
        );
        for (EntityRem rem : list) {
            if (rem.isEntityAlive()) {
                rem.onOwnerSleep(event.getEntityPlayer(), event.getPos());
                break;
            }
        }
    }

    @SubscribeEvent
    public void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (event.getEntityPlayer().world.isRemote) return;
        boolean sleptThroughNight = !event.wakeImmediately() && !event.updateWorld();
        List<EntityRem> list = event.getEntityPlayer().world.getEntitiesWithinAABB(
            EntityRem.class,
            event.getEntityPlayer().getEntityBoundingBox().grow(16.0D)
        );
        for (EntityRem rem : list) {
            if (rem.isEntityAlive()) {
                rem.onOwnerWakeUp(event.getEntityPlayer(), sleptThroughNight);
            }
        }
    }
}
