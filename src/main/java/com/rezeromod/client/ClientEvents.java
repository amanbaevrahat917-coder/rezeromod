package com.rezeromod.client;

import com.rezeromod.ModConfig;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class ClientEvents {

    private EntityRem findActiveRem(EntityPlayer player) {
        if (player == null || player.world == null) return null;
        List<EntityRem> list = player.world.getEntitiesWithinAABB(
            EntityRem.class,
            player.getEntityBoundingBox().grow(4.0D, 2.5D, 4.0D)
        );
        for (EntityRem rem : list) {
            if (rem.kissWeight > 0.01F || rem.getKissTimer() > 0
                || rem.intimateWeight > 0.01F || rem.getIntimateTimer() > 0) {
                return rem;
            }
        }
        return null;
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        if (!ModConfig.kissCameraZoom) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findActiveRem(event.getEntity());
        if (rem == null) return;

        float pt = mc.getRenderPartialTicks();
        float kiss = rem.getSmoothKiss(pt);
        float intimate = rem.getSmoothIntimate(pt);

        if (kiss > 0.01F) {
            event.setNewfov(event.getFov() * (1.0F - 0.30F * kiss));
        } else if (intimate > 0.01F) {
            event.setNewfov(event.getFov() * (1.0F - 0.16F * intimate));
        }
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (!ModConfig.kissCameraZoom) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findActiveRem(mc.player);
        if (rem == null) return;

        float pt = (float) event.getRenderPartialTicks();
        float kiss = rem.getSmoothKiss(pt);
        float intimate = rem.getSmoothIntimate(pt);
        float weight = Math.max(kiss, intimate * 0.75F);
        if (weight <= 0.01F) return;

        double dx = rem.posX - mc.player.posX;
        double dz = rem.posZ - mc.player.posZ;
        double dy = (rem.posY + 1.44D) - (mc.player.posY + mc.player.getEyeHeight());
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        // +90.0D вместо -90.0D: в Forge 1.12.2 CameraSetup передаёт (rotationYaw + 180)
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) + 90.0D);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.max(0.01D, horizDist))));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - event.getYaw());
        float pitchDiff = targetPitch - event.getPitch();

        event.setYaw(event.getYaw() + yawDiff * weight * 0.75F);
        event.setPitch(event.getPitch() + pitchDiff * weight * 0.75F);
        if (kiss > 0.01F) {
            event.setRoll(event.getRoll() + 3.5F * kiss);
        }
    }
}
