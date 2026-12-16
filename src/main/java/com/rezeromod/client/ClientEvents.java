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

    private EntityRem findKissingRem(EntityPlayer player) {
        if (player == null || player.world == null) return null;
        List<EntityRem> list = player.world.getEntitiesWithinAABB(
            EntityRem.class,
            player.getEntityBoundingBox().grow(3.5D, 2.5D, 3.5D)
        );
        for (EntityRem rem : list) {
            if (rem.kissWeight > 0.01F || rem.getKissTimer() > 0) {
                return rem;
            }
        }
        return null;
    }

    // Плавный кинематографичный зум камеры при поцелуе (без проваливания сквозь голову)
    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        if (!ModConfig.kissCameraZoom) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findKissingRem(event.getEntity());
        if (rem == null) return;

        float kiss = rem.getSmoothKiss(mc.getRenderPartialTicks());
        if (kiss > 0.01F) {
            event.setNewfov(event.getFov() * (1.0F - 0.30F * kiss));
        }
    }

    // Мягкая наводка взгляда на лицо Рем и лёгкий романтический наклон камеры
    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (!ModConfig.kissCameraZoom) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findKissingRem(mc.player);
        if (rem == null) return;

        float pt = (float) event.getRenderPartialTicks();
        float kiss = rem.getSmoothKiss(pt);
        if (kiss <= 0.01F) return;

        double dx = rem.posX - mc.player.posX;
        double dz = rem.posZ - mc.player.posZ;
        double dy = (rem.posY + 1.44D) - (mc.player.posY + mc.player.getEyeHeight());
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.max(0.01D, horizDist))));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - event.getYaw());
        float pitchDiff = targetPitch - event.getPitch();

        event.setYaw(event.getYaw() + yawDiff * kiss * 0.75F);
        event.setPitch(event.getPitch() + pitchDiff * kiss * 0.75F);
        event.setRoll(event.getRoll() + 3.5F * kiss);
    }
}
