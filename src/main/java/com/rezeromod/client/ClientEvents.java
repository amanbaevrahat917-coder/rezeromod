package com.rezeromod.client;

import com.rezeromod.ModConfig;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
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
            if (rem.patWeight > 0.01F || rem.getPatTimer() > 0
                || rem.kissWeight > 0.01F || rem.getKissTimer() > 0
                || rem.intimateWeight > 0.01F || rem.getIntimateTimer() > 0) {
                return rem;
            }
        }
        return null;
    }

    // 1. Анимация твоей руки от первого лица: рука тянется вперёд и реально гладит Рем по голове
    @SubscribeEvent
    public void onRenderHand(RenderSpecificHandEvent event) {
        if (event.getHand() != EnumHand.MAIN_HAND || !event.getItemStack().isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findActiveRem(mc.player);
        if (rem == null) return;

        float pt = event.getPartialTicks();
        float pat = rem.getSmoothPat(pt);
        if (pat <= 0.01F) return;

        // Отменяем стандартный рендер руки и рисуем нашу плавную анимацию поглаживания
        event.setCanceled(true);

        float ticks = rem.ticksExisted + pt;
        float stroke = MathHelper.sin(ticks * 0.45F);      // Плавное движение ладонью вперёд-назад
        float gentlePress = MathHelper.cos(ticks * 0.45F); // Лёгкое нажатие сверху вниз

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();

        // Вытягиваем руку к центру экрана (к макушке Рем)
        GlStateManager.translate(
            0.35F - 0.30F * pat + stroke * 0.04F * pat,
            -0.38F + 0.32F * pat - Math.abs(gentlePress) * 0.05F * pat,
            -0.65F - 0.32F * pat + stroke * 0.08F * pat
        );

        // Поворачиваем кисть ладонью вниз, как при настоящем поглаживании
        GlStateManager.rotate(18.0F * pat + stroke * 8.0F * pat, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-68.0F * pat + gentlePress * 10.0F * pat, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-15.0F * pat, 0.0F, 0.0F, 1.0F);

        mc.getTextureManager().bindTexture(mc.player.getLocationSkin());
        Render<?> render = mc.getRenderManager().getEntityRenderObject(mc.player);
        if (render instanceof RenderPlayer) {
            ((RenderPlayer) render).renderRightArm(mc.player);
        }

        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    // 2. Лёгкий зум при поцелуе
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
            event.setNewfov(event.getFov() * (1.0F - 0.18F * kiss));
        } else if (intimate > 0.01F) {
            event.setNewfov(event.getFov() * (1.0F - 0.14F * intimate));
        }
    }

    // 3. Реальный наклон головы вперёд к губам при поцелуе и мягкая наводка на голову при поглаживании
    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (!ModConfig.kissCameraZoom) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findActiveRem(mc.player);
        if (rem == null) return;

        float pt = (float) event.getRenderPartialTicks();
        float pat = rem.getSmoothPat(pt);
        float kiss = rem.getSmoothKiss(pt);
        float intimate = rem.getSmoothIntimate(pt);

        float weight = Math.max(kiss, Math.max(pat * 0.55F, intimate * 0.70F));
        if (weight <= 0.01F) return;

        // Точка, куда смотрим: при поглаживании — макушка (1.62), при поцелуе — губы (1.42)
        double targetHeight = (pat > kiss) ? 1.62D : 1.42D;
        double dx = rem.posX - mc.player.posX;
        double dz = rem.posZ - mc.player.posZ;
        double dy = (rem.posY + targetHeight) - (mc.player.posY + mc.player.getEyeHeight());
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) + 90.0D);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.max(0.01D, horizDist))));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - event.getYaw());
        float pitchDiff = targetPitch - event.getPitch();

        event.setYaw(event.getYaw() + yawDiff * weight * 0.80F);
        event.setPitch(event.getPitch() + pitchDiff * weight * 0.80F);

        // При поцелуе физически подаём голову игрока вперёд к губам Рем и слегка наклоняем голову вбок
        if (kiss > 0.01F) {
            event.setRoll(event.getRoll() + 5.0F * kiss);
            GlStateManager.translate(0.0F, -0.06F * kiss, 0.42F * kiss);
        }
    }
}
