package com.rezeromod.client.render;

import com.rezeromod.ReZeroMod;
import com.rezeromod.client.model.ModelRem;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class RenderRem extends RenderLiving<EntityRem> {

    public static final ResourceLocation REM_TEXTURE =
        new ResourceLocation(ReZeroMod.MODID, "textures/entity/rem.png");

    public RenderRem(RenderManager rendermanagerIn) {
        super(rendermanagerIn, new ModelRem(), 0.45F);
        this.addLayer(new LayerRemFace(this));
    }

    @Override
    protected void applyRotations(EntityRem entityLiving, float p_77043_2_, float rotationYaw, float partialTicks) {
        super.applyRotations(entityLiving, p_77043_2_, rotationYaw, partialTicks);

        float intimate = entityLiving.getSmoothIntimate(partialTicks);
        if (intimate > 0.001F) {
            // Опускаем на пол и подтягиваем ближе к игроку (-Z), чтобы не улетала далеко
            GlStateManager.translate(0.0F, 0.16F * intimate, -0.35F * intimate);
            GlStateManager.rotate(90.0F * intimate, 1.0F, 0.0F, 0.0F);
        }
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityRem entity) {
        return REM_TEXTURE;
    }
}
