package com.rezeromod.client;

import com.rezeromod.ModConfig;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class ClientEvents {

    private static long whiteFlashEndTime = 0L;
    private static long whiteFlashDuration = 1000L;

    public static void triggerWhiteFlash(long durationMs) {
        whiteFlashDuration = Math.max(100L, durationMs);
        whiteFlashEndTime = System.currentTimeMillis() + whiteFlashDuration;
    }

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

    // 1. Белая полоска прогресса + подсказка «Нажми Shift» + полубелая вспышка на 1 секунду
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        ScaledResolution sr = new ScaledResolution(mc);

        // Полубелая вспышка экрана на 1 секунду после нажатия Shift
        long remaining = whiteFlashEndTime - System.currentTimeMillis();
        if (remaining > 0L) {
            float ratio = (float) remaining / (float) whiteFlashDuration;
            int alpha = (int) (MathHelper.clamp(ratio, 0.0F, 1.0F) * 165.0F);
            int color = (alpha << 24) | 0x00FFFFFF;

            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            Gui.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), color);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        EntityRem rem = findActiveRem(mc.player);
        if (rem == null) return;

        int timer = rem.getIntimateTimer();
        if (timer <= 0) return;

        float pt = event.getPartialTicks();
        float smoothTimer = (timer >= EntityRem.INTIMATE_MAX)
            ? EntityRem.INTIMATE_MAX
            : Math.min(EntityRem.INTIMATE_MAX, timer + pt);
        float progress = MathHelper.clamp(smoothTimer / (float) EntityRem.INTIMATE_MAX, 0.0F, 1.0F);

        int barWidth = 144;
        int barHeight = 8;
        int x = (sr.getScaledWidth() - barWidth) / 2;
        int y = sr.getScaledHeight() - 56;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();

        Gui.drawRect(x - 2, y - 2, x + barWidth + 2, y + barHeight + 2, 0xCC101014);
        Gui.drawRect(x, y, x + barWidth, y + barHeight, 0x44FFFFFF);
        int fillWidth = (int) (barWidth * progress);
        if (fillWidth > 0) {
            Gui.drawRect(x, y, x + fillWidth, y + barHeight, 0xFFFFFFFF);
        }

        // Когда полоска заполнилась — просим нажать Shift
        if (timer >= EntityRem.INTIMATE_MAX) {
            String hint = "Нажми Shift";
            int textW = mc.fontRenderer.getStringWidth(hint);
            mc.fontRenderer.drawStringWithShadow(hint, (sr.getScaledWidth() - textW) / 2.0F, y - 14.0F, 0xFFFFFF);
        }

        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    // 2. Рука игрока при поглаживании
    @SubscribeEvent
    public void onRenderHand(RenderSpecificHandEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.thirdPersonView != 0) return;

        EntityRem rem = findActiveRem(mc.player);
        if (rem == null) return;

        float pt = event.getPartialTicks();
        if (rem.getSmoothIntimate(pt) > 0.15F) {
            event.setCanceled(true);
            return;
        }

        if (event.getHand() != EnumHand.MAIN_HAND || !event.getItemStack().isEmpty()) return;

        float pat = rem.getSmoothPat(pt);
        if (pat <= 0.01F) return;

        event.setCanceled(true);

        float ticks = rem.ticksExisted + pt;
        float stroke = MathHelper.sin(ticks * 0.45F);
        float gentlePress = MathHelper.cos(ticks * 0.45F);

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();

        GlStateManager.translate(
            0.35F - 0.30F * pat + stroke * 0.04F * pat,
            -0.38F + 0.32F * pat - Math.abs(gentlePress) * 0.05F * pat,
            -0.65F - 0.32F * pat + stroke * 0.08F * pat
        );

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

    // 3. Зум камеры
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
            event.setNewfov(event.getFov() * (1.0F - 0.10F * intimate));
        }
    }

    // 4. Камера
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

        if (intimate > 0.01F) {
            float pulse = MathHelper.sin((rem.ticksExisted + pt) * 0.52F);
            float targetPitch = 52.0F + pulse * 3.5F;
            float pitchDiff = targetPitch - event.getPitch();
            event.setPitch(event.getPitch() + pitchDiff * intimate * 0.85F);

            GlStateManager.translate(0.0F, (0.82F + pulse * 0.05F) * intimate, (0.18F + pulse * 0.14F) * intimate);
            return;
        }

        float weight = Math.max(kiss, pat * 0.55F);
        if (weight <= 0.01F) return;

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

        if (kiss > 0.01F) {
            event.setRoll(event.getRoll() + 5.0F * kiss);
            GlStateManager.translate(0.0F, -0.06F * kiss, 0.42F * kiss);
        }
    }
}
