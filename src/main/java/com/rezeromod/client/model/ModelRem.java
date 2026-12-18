package com.rezeromod.client.model;

import com.rezeromod.entity.EntityRem;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;

public class ModelRem extends ModelPlayer {

    public ModelRenderer bust;
    private float partialTicks;

    public ModelRem() {
        super(0.0F, true);

        this.bust = new ModelRenderer(this, 19, 21);
        this.bust.addBox(-3.0F, 0.0F, -2.2F, 6, 3, 2, 0.15F);
        this.bust.setRotationPoint(0.0F, 2.2F, -1.8F);
        this.bust.rotateAngleX = -0.35F;

        this.bipedBody.addChild(this.bust);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTickTime) {
        super.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTickTime);
        this.partialTicks = partialTickTime;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        this.bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedRightArm.setRotationPoint(-5.0F, 2.5F, 0.0F);
        this.bipedLeftArm.setRotationPoint(5.0F, 2.5F, 0.0F);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);

        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);

        this.bipedHead.rotateAngleZ = 0.0F;
        this.bipedBody.rotateAngleX = 0.0F;
        this.bipedRightLeg.rotateAngleZ = 0.0F;
        this.bipedLeftLeg.rotateAngleZ = 0.0F;

        this.bipedHead.rotateAngleY = MathHelper.clamp(this.bipedHead.rotateAngleY, -1.1F, 1.1F);
        this.bipedHead.rotateAngleX = MathHelper.clamp(this.bipedHead.rotateAngleX, -0.8F, 0.8F);

        if (!(entityIn instanceof EntityRem)) return;
        EntityRem rem = (EntityRem) entityIn;

        float pat = rem.getSmoothPat(this.partialTicks);
        float kiss = rem.getSmoothKiss(this.partialTicks);
        float intimate = rem.getSmoothIntimate(this.partialTicks);
        float sleep = rem.getSmoothSleep(this.partialTicks);
        float shy = rem.getSmoothShy(this.partialTicks);

        // 1. Живое дыхание
        float breath = MathHelper.sin(ageInTicks * 0.08F) * 0.025F;
        this.bipedRightArm.rotateAngleZ += breath + 0.04F;
        this.bipedLeftArm.rotateAngleZ -= breath + 0.04F;
        this.bust.rotateAngleX = -0.35F + breath * 0.45F;

        // 2. Поглаживание по голове
        if (pat > 0.001F) {
            float leanAngle = pat * 0.28F;
            float patWave = MathHelper.sin(ageInTicks * 0.45F) * pat;

            float offsetZ = -MathHelper.sin(leanAngle) * 12.0F;
            float offsetY = (1.0F - MathHelper.cos(leanAngle)) * 12.0F + Math.abs(patWave) * 0.32F;

            this.bipedBody.rotateAngleX += leanAngle;
            this.bipedBody.rotationPointZ += offsetZ;
            this.bipedBody.rotationPointY += offsetY;

            this.bipedHead.rotationPointZ += offsetZ;
            this.bipedHead.rotationPointY += offsetY;
            this.bipedRightArm.rotationPointZ += offsetZ;
            this.bipedRightArm.rotationPointY += offsetY;
            this.bipedLeftArm.rotationPointZ += offsetZ;
            this.bipedLeftArm.rotationPointY += offsetY;

            this.bipedHead.rotateAngleX = (this.bipedHead.rotateAngleX * (1.0F - pat)) + (0.22F * pat) + (patWave * 0.08F);
            this.bipedHead.rotateAngleZ += (0.22F * pat) + (patWave * 0.06F);

            this.bipedRightArm.rotateAngleX = -0.45F * pat;
            this.bipedRightArm.rotateAngleY = -0.30F * pat;
            this.bipedLeftArm.rotateAngleX = -0.45F * pat;
            this.bipedLeftArm.rotateAngleY = 0.30F * pat;
        }

        // 3. Поцелуй в губы
        if (kiss > 0.001F) {
            float leanAngle = kiss * 0.20F;
            float offsetZ = -MathHelper.sin(leanAngle) * 12.0F;
            float offsetY = (1.0F - MathHelper.cos(leanAngle)) * 12.0F;

            this.bipedBody.rotateAngleX += leanAngle;
            this.bipedBody.rotationPointZ += offsetZ;
            this.bipedBody.rotationPointY += offsetY;

            this.bipedHead.rotationPointZ += offsetZ;
            this.bipedHead.rotationPointY += offsetY;
            this.bipedRightArm.rotationPointZ += offsetZ;
            this.bipedRightArm.rotationPointY += offsetY;
            this.bipedLeftArm.rotationPointZ += offsetZ;
            this.bipedLeftArm.rotationPointY += offsetY;

            this.bipedHead.rotateAngleX = (this.bipedHead.rotateAngleX * (1.0F - kiss)) - (0.16F * kiss);
            this.bipedHead.rotateAngleZ += 0.16F * kiss;

            this.bipedRightArm.rotateAngleX = -0.78F * kiss;
            this.bipedRightArm.rotateAngleY = -0.25F * kiss;
            this.bipedLeftArm.rotateAngleX = -0.78F * kiss;
            this.bipedLeftArm.rotateAngleY = 0.25F * kiss;
        }

        // 4. Анимация лёжа под игроком
        if (intimate > 0.001F) {
            float pulse = MathHelper.sin(ageInTicks * 0.52F);
            float bounce = MathHelper.cos(ageInTicks * 0.52F);

            float slide = pulse * 0.9F * intimate;
            this.bipedBody.rotationPointY += slide;
            this.bipedHead.rotationPointY += slide;
            this.bipedRightArm.rotationPointY += slide;
            this.bipedLeftArm.rotationPointY += slide;
            this.bipedRightLeg.rotationPointY += slide;
            this.bipedLeftLeg.rotationPointY += slide;

            this.bipedBody.rotateAngleX = (0.04F + pulse * 0.04F) * intimate;

            this.bipedRightLeg.rotateAngleX = (-0.35F + pulse * 0.08F) * intimate;
            this.bipedLeftLeg.rotateAngleX = (-0.35F + pulse * 0.08F) * intimate;
            this.bipedRightLeg.rotateAngleZ = (0.55F + bounce * 0.04F) * intimate;
            this.bipedLeftLeg.rotateAngleZ = (-0.55F - bounce * 0.04F) * intimate;

            this.bipedRightArm.rotateAngleX = (-0.85F + pulse * 0.08F) * intimate;
            this.bipedLeftArm.rotateAngleX = (-0.85F + pulse * 0.08F) * intimate;
            this.bipedRightArm.rotateAngleZ = 0.45F * intimate;
            this.bipedLeftArm.rotateAngleZ = -0.45F * intimate;

            this.bipedHead.rotateAngleX = (0.18F + pulse * 0.06F) * intimate;
            this.bipedHead.rotateAngleY = (bounce * 0.14F) * intimate;
            this.bipedHead.rotateAngleZ = (0.10F + pulse * 0.05F) * intimate;

            this.bust.rotateAngleX = -0.35F + bounce * 0.14F * intimate;
        }

        // 4.5 Сонная поза и медленное дыхание
        if (sleep > 0.001F) {
            float slowBreath = MathHelper.sin(ageInTicks * 0.05F);
            this.bipedHead.rotateAngleX = 0.08F * sleep;
            this.bipedHead.rotateAngleY = 0.25F * sleep;
            this.bipedHead.rotateAngleZ = 0.10F * sleep;

            this.bipedRightArm.rotateAngleX = (-0.25F + slowBreath * 0.04F) * sleep;
            this.bipedLeftArm.rotateAngleX = (-0.25F + slowBreath * 0.04F) * sleep;
            this.bipedRightArm.rotateAngleZ = 0.12F * sleep;
            this.bipedLeftArm.rotateAngleZ = -0.12F * sleep;

            this.bipedRightLeg.rotateAngleX = 0.0F;
            this.bipedLeftLeg.rotateAngleX = 0.0F;
            this.bipedRightLeg.rotateAngleZ = 0.05F * sleep;
            this.bipedLeftLeg.rotateAngleZ = -0.05F * sleep;

            this.bust.rotateAngleX = -0.35F + slowBreath * 0.06F * sleep;
        }

        // 5. Смущённый отвод головы после действий
        if (shy > 0.001F) {
            int side = rem.getShySide();
            this.bipedHead.rotateAngleY += side * 0.48F * shy;
            this.bipedHead.rotateAngleX += 0.14F * shy;
            this.bipedHead.rotateAngleZ -= side * 0.10F * shy;

            this.bipedRightArm.rotateAngleX += -0.35F * shy;
            this.bipedRightArm.rotateAngleY += -0.26F * shy;
            this.bipedLeftArm.rotateAngleX += -0.35F * shy;
            this.bipedLeftArm.rotateAngleY += 0.26F * shy;
        }

        copyModelAngles(this.bipedHead, this.bipedHeadwear);
        copyModelAngles(this.bipedBody, this.bipedBodyWear);
        copyModelAngles(this.bipedRightArm, this.bipedRightArmwear);
        copyModelAngles(this.bipedLeftArm, this.bipedLeftArmwear);
        copyModelAngles(this.bipedRightLeg, this.bipedRightLegwear);
        copyModelAngles(this.bipedLeftLeg, this.bipedLeftLegwear);
    }
}
