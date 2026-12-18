package com.rezeromod.client.render;

import com.rezeromod.ReZeroMod;
import com.rezeromod.client.model.ModelRem;
import com.rezeromod.entity.EntityRem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class LayerRemFace implements LayerRenderer<EntityRem> {

    private final RenderRem renderer;
    private final ModelRenderer oniHornModel;

    private boolean initialized = false;
    private ResourceLocation blushTex;
    private ResourceLocation eyesPatTex;
    private ResourceLocation eyesKissTex;
    private ResourceLocation eyesShyLeftTex;
    private ResourceLocation eyesShyRightTex;

    public LayerRemFace(RenderRem renderer) {
        this.renderer = renderer;
        ModelRem model = (ModelRem) renderer.getMainModel();
        this.oniHornModel = new ModelRenderer(model, 0, 0);
        // Аккуратный рог Они: основание чуть шире, к вершине сужается
        this.oniHornModel.addBox(-0.6F, -2.5F, -0.6F, 1, 3, 1, 0.1F);
        this.oniHornModel.addBox(-0.4F, -4.0F, -0.4F, 1, 2, 1, -0.15F);
    }

        @Override
    public void doRenderLayer(EntityRem rem, float limbSwing, float limbSwingAmount,
                              float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (rem.isInvisible()) return;
        initTexturesIfNeeded();

        ModelRem model = (ModelRem) this.renderer.getMainModel();
        float blush = rem.getSmoothBlush(partialTicks);
        float pat = rem.getSmoothPat(partialTicks);
        float kiss = rem.getSmoothKiss(partialTicks);
        float intimate = rem.getSmoothIntimate(partialTicks);
        float shy = rem.getSmoothShy(partialTicks);
        float oni = rem.getSmoothOni(partialTicks);

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset(-1.0F, -1.0F);

        if (blush > 0.02F) {
            this.renderer.bindTexture(this.blushTex);
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(1.0F, blush * 0.95F));
            model.bipedHead.render(scale);
        }

        if (intimate > 0.20F) {
            this.renderer.bindTexture(this.eyesKissTex);
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(1.0F, intimate * 1.45F));
            model.bipedHead.render(scale);
        } else if (kiss > 0.22F) {
            this.renderer.bindTexture(this.eyesKissTex);
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(1.0F, kiss * 1.45F));
            model.bipedHead.render(scale);
        } else if (pat > 0.22F) {
            this.renderer.bindTexture(this.eyesPatTex);
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(1.0F, pat * 1.45F));
            model.bipedHead.render(scale);
        } else if (shy > 0.28F) {
            this.renderer.bindTexture(rem.getShySide() >= 0 ? this.eyesShyRightTex : this.eyesShyLeftTex);
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(1.0F, shy * 1.35F));
            model.bipedHead.render(scale);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disablePolygonOffset();

        if (oni > 0.02F) {
            GlStateManager.pushMatrix();
            model.bipedHead.postRender(scale);
            GlStateManager.translate(0.0F, -0.39F, -0.25F);
            GlStateManager.rotate(22.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(0.85F, oni, 0.85F);

            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.color(1.0F, 0.95F, 0.99F, Math.min(1.0F, oni * 1.1F));
            this.oniHornModel.render(scale);
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }

        GlStateManager.disableBlend();
    }
    @Override
    public boolean shouldCombineTextures() {
        return false;
    }

    private void initTexturesIfNeeded() {
        if (this.initialized) return;
        this.initialized = true;

        int skinColor = sampleSkinTone();

        this.blushTex = loadOrCreate("textures/entity/rem_blush.png", "rem_blush_gen", createBlushImage());
        this.eyesPatTex = loadOrCreate("textures/entity/rem_eyes_pat.png", "rem_pat_gen", createPatEyesImage(skinColor));
        this.eyesKissTex = loadOrCreate("textures/entity/rem_eyes_kiss.png", "rem_kiss_gen", createKissEyesImage(skinColor));
        this.eyesShyLeftTex = loadOrCreate("textures/entity/rem_eyes_shy.png", "rem_shy_l_gen", createShyEyesImage(skinColor, -1));
        this.eyesShyRightTex = loadOrCreate("textures/entity/rem_eyes_shy.png", "rem_shy_r_gen", createShyEyesImage(skinColor, 1));
    }

    private ResourceLocation loadOrCreate(String path, String dynamicName, BufferedImage fallback) {
        ResourceLocation custom = new ResourceLocation(ReZeroMod.MODID, path);
        try {
            IResource res = Minecraft.getMinecraft().getResourceManager().getResource(custom);
            if (res != null) {
                return custom;
            }
        } catch (Exception ignored) {
        }
        return Minecraft.getMinecraft().getTextureManager()
            .getDynamicTextureLocation(dynamicName, new DynamicTexture(fallback));
    }

    private int sampleSkinTone() {
        try {
            IResource res = Minecraft.getMinecraft().getResourceManager().getResource(RenderRem.REM_TEXTURE);
            BufferedImage img = ImageIO.read(res.getInputStream());
            if (img != null && img.getWidth() >= 64 && img.getHeight() >= 64) {
                // Берём цвет переносицы/щеки со скина (масштабируем под любой размер скина)
                int sx = (11 * img.getWidth()) / 64;
                int sy = (13 * img.getHeight()) / 64;
                int argb = img.getRGB(sx, sy);
                if (((argb >> 24) & 0xFF) > 128) {
                    return 0xFF000000 | (argb & 0x00FFFFFF);
                }
            }
        } catch (Exception ignored) {
        }
        return 0xFFFCE2D4; // Светлый аниме-оттенок кожи по умолчанию
    }

    // 128x128: передняя сторона лица находится в x = 16..31, y = 16..31
    private BufferedImage createBlushImage() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        int softPink = 0xAAFF7DA0;
        int deepPink = 0xDDFF5C8A;

        // Левая и правая щёчки
        for (int x = 17; x <= 21; x++) {
            img.setRGB(x, 26, softPink);
            img.setRGB(x, 27, (x == 18 || x == 20) ? deepPink : softPink);
        }
        for (int x = 26; x <= 30; x++) {
            img.setRGB(x, 26, softPink);
            img.setRGB(x, 27, (x == 27 || x == 29) ? deepPink : softPink);
        }
        return img;
    }

    // Милые закрытые улыбающиеся глазки (^ ^) для поглаживания
    private BufferedImage createPatEyesImage(int skin) {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        int lash = 0xFF28223A;
        fillEyeSockets(img, skin);

        // Левый глаз (^): дуга вверх
        img.setRGB(18, 25, lash);
        img.setRGB(19, 24, lash);
        img.setRGB(20, 24, lash);
        img.setRGB(21, 25, lash);

        // Правый глаз (^): дуга вверх
        img.setRGB(26, 25, lash);
        img.setRGB(27, 24, lash);
        img.setRGB(28, 24, lash);
        img.setRGB(29, 25, lash);
        return img;
    }

    // Нежно сомкнутые реснички (︶ ︶) для поцелуя
    private BufferedImage createKissEyesImage(int skin) {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        int lash = 0xFF28223A;
        int softLash = 0xAA3D3556;
        fillEyeSockets(img, skin);

        // Левый глаз: мягкий изгиб вниз
        img.setRGB(18, 24, softLash);
        img.setRGB(19, 25, lash);
        img.setRGB(20, 25, lash);
        img.setRGB(21, 24, lash);

        // Правый глаз: мягкий изгиб вниз
        img.setRGB(26, 24, lash);
        img.setRGB(27, 25, lash);
        img.setRGB(28, 25, lash);
        img.setRGB(29, 24, softLash);
        return img;
    }

    // Смущённый взгляд в сторону (dir = -1 влево, 1 вправо)
    private BufferedImage createShyEyesImage(int skin, int dir) {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        int white = 0xFFFDFDFF;
        int iris = 0xFF5FA8F5;
        int pupil = 0xFF254B88;
        int lash = 0xFF28223A;
        fillEyeSockets(img, skin);

        drawShyEye(img, 18, dir, white, iris, pupil, lash);
        drawShyEye(img, 26, dir, white, iris, pupil, lash);
        return img;
    }

    private void drawShyEye(BufferedImage img, int startX, int dir, int white, int iris, int pupil, int lash) {
        // Верхняя ресница
        for (int x = startX; x < startX + 4; x++) {
            img.setRGB(x, 22, lash);
            img.setRGB(x, 23, white);
            img.setRGB(x, 24, white);
            img.setRGB(x, 25, white);
        }
        // Смещённая голубая радужка Рем
        int ix = (dir > 0) ? (startX + 2) : startX;
        img.setRGB(ix, 23, pupil);
        img.setRGB(ix + 1, 23, iris);
        img.setRGB(ix, 24, iris);
        img.setRGB(ix + 1, 24, pupil);
        img.setRGB(ix, 25, iris);
        img.setRGB(ix + 1, 25, iris);
    }

    private void fillEyeSockets(BufferedImage img, int skin) {
        for (int y = 22; y <= 25; y++) {
            for (int x = 18; x <= 21; x++) img.setRGB(x, y, skin);
            for (int x = 26; x <= 29; x++) img.setRGB(x, y, skin);
        }
    }
}
