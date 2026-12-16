package com.rezeromod.client.render;

import com.rezeromod.ReZeroMod;
import com.rezeromod.client.model.ModelRem;
import com.rezeromod.entity.EntityRem;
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

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityRem entity) {
        return REM_TEXTURE;
    }
}
