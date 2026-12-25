package mods.flammpfeil.slashblade.client.renderer.util;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BindGroupLayouts;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Face;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import mods.flammpfeil.slashblade.client.renderer.special.state.BladeItemRenderState;
import mods.flammpfeil.slashblade.compat.iris.IrisCompat;
import mods.flammpfeil.slashblade.event.client.RenderOverrideEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.awt.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import static net.minecraft.client.renderer.rendertype.TextureTransform.ENTITY_GLINT_TEXTURING;
import static net.minecraft.client.renderer.rendertype.TextureTransform.GLINT_TEXTURING;

public class BladeRenderState {

    private static final Color defaultColor = Color.white;
    private static Color col = defaultColor;

    public static void setCol(int rgba) {
        setCol(rgba, true);
    }

    public static void setCol(int rgb, boolean hasAlpha) {
        setCol(new Color(rgb, hasAlpha));
    }

    public static void setCol(Color value) {
        col = value;
    }

    public static final int MAX_LIGHT = 15728864;

    public static void resetCol() {
        col = defaultColor;
    }

    public static void renderOverrided(BladeItemRenderState state, WavefrontObject model, String target, Identifier texture,
                                       PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {

        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector,
                packedLightIn, BladeRenderState::getSlashBladeBlend, true);
    }

    public static void renderOverridedColorWrite(BladeItemRenderState state, WavefrontObject model, String target,
                                                 Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {
        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector, packedLightIn,
                BladeRenderState::getSlashBladeBlendColorWrite, true);
    }

    public static void renderChargeEffect(BladeItemRenderState state, float f, WavefrontObject model, String target,
                                          Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {
        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector, packedLightIn,
                (loc) -> BladeRenderState.getChargeEffect(loc, f * 0.1F % 1.0F, f * 0.01F % 1.0F), false);
    }

    public static void renderOverridedLuminous(BladeItemRenderState state, WavefrontObject model, String target,
                                               Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {
        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector, packedLightIn,
                BladeRenderState::getSlashBladeBlendLuminous, false);
    }

    public static void renderOverridedLuminousDepthWrite(BladeItemRenderState state, WavefrontObject model, String target,
                                                         Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {
        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector, packedLightIn,
                BladeRenderState::getSlashBladeBlendLuminousDepthWrite, false);
    }

    public static void renderOverridedReverseLuminous(BladeItemRenderState state, WavefrontObject model, String target,
                                                      Identifier texture, PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn) {
        renderOverrided(state, model, target, texture, matrixStackIn, submitNodeCollector, packedLightIn,
                BladeRenderState::getSlashBladeBlendReverseLuminous, false);
    }

    public static void renderOverrided(BladeItemRenderState state, WavefrontObject model, String target, Identifier texture,
                                       PoseStack matrixStackIn, SubmitNodeCollector submitNodeCollector, int packedLightIn,
                                       Function<Identifier, RenderType> getRenderType, boolean enableEffect) {
        RenderOverrideEvent event = RenderOverrideEvent.onRenderOverride(state, model, target, texture, matrixStackIn,
                submitNodeCollector, packedLightIn, getRenderType, enableEffect);

        try {
            if (event.isCanceled())
                return;

            Identifier loc = event.getTexture();

            RenderType rt = event.getGetRenderType().apply(loc);// getSlashBladeBlendLuminous(event.getTexture());

            int color = ARGB.color(
                    col.getAlpha(),
                    col.getRed(),
                    col.getGreen(),
                    col.getBlue()
            );

            submitNodeCollector.submitCustomGeometry(matrixStackIn, rt, (pose, vb) -> {
                matrixStackIn.pushPose();
                matrixStackIn.last().set(pose);
                event.getModel().tessellateOnly(vb, matrixStackIn, event.getPackedLightIn(), color, event.getTarget());
                matrixStackIn.popPose();
            });

            if (state.hasFoil && event.isEnableEffect()) {
                RenderType type = target.startsWith("item_") ? BladeRenderState.SLASHBLADE_ITEM_GLINT : BladeRenderState.SLASHBLADE_GLINT;
                submitNodeCollector.submitCustomGeometry(matrixStackIn, type, (pose, vb) -> {
                    matrixStackIn.pushPose();
                    matrixStackIn.last().set(pose);
                    event.getModel().tessellateOnly(vb, matrixStackIn, event.getPackedLightIn(), color, event.getTarget());
                    matrixStackIn.popPose();
                });
            }

        } finally {
            Face.resetAlphaOverride();
            Face.resetUvOperator();
            resetCol();
        }
    }


    // ---- 26.3 pipeline snippets (mirror vanilla RenderPipelines snippets, which are not public in 26.3) ----
    private static final RenderPipeline.Snippet SB_GLOBALS_SNIPPET = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_MATRICES_FOG_SNIPPET = RenderPipeline.builder(SB_GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_MATRICES_FOG_LIGHT_DIR_SNIPPET = RenderPipeline.builder(SB_MATRICES_FOG_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_ENTITY_NO_LIGHTMAP_SNIPPET = RenderPipeline.builder(SB_MATRICES_FOG_SNIPPET)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_ENTITY_SNIPPET = RenderPipeline.builder(SB_ENTITY_NO_LIGHTMAP_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_ENTITY_EMISSIVE_SNIPPET = RenderPipeline.builder(SB_MATRICES_FOG_LIGHT_DIR_SNIPPET)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withShaderDefine("EMISSIVE")
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .buildSnippet();
    private static final RenderPipeline.Snippet SB_ENERGY_SWIRL_SNIPPET = RenderPipeline.builder(SB_MATRICES_FOG_SNIPPET)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withShaderDefine("APPLY_TEXTURE_MATRIX")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .buildSnippet();

    private static RenderPipeline translucentCullPipeline() {
        return RenderPipeline.builder(SB_ENTITY_SNIPPET)
                .withLocation("pipeline/entity_translucent_cull")
                .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .build();
    }

    private static RenderPipeline emissivePipeline(BlendFunction blend, boolean cull) {
        RenderPipeline.Builder builder = RenderPipeline.builder(SB_ENTITY_EMISSIVE_SNIPPET)
                .withLocation("pipeline/entity_translucent_emissive")
                .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                .withShaderDefine("PER_FACE_LIGHTING")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                .withColorTargetState(new ColorTargetState(blend))
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES);
        if (!cull)
            builder.withCull(false);
        return builder.build();
    }

    private static RenderPipeline glintPipeline() {
        return RenderPipeline.builder(SB_MATRICES_FOG_SNIPPET)
                .withLocation("pipeline/glint")
                .withVertexShader("core/glint")
                .withFragmentShader("core/glint")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withCull(false)
                .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false))
                .build();
    }

    private static RenderPipeline energySwirlPipeline() {
        return RenderPipeline.builder(SB_ENERGY_SWIRL_SNIPPET)
                .withLocation("pipeline/energy_swirl")
                .withColorTargetState(new ColorTargetState(LIGHTNING_ADDITIVE_TRANSPARENCY))
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .build();
    }

    protected static final BlendFunction LIGHTNING_ADDITIVE_TRANSPARENCY = new BlendFunction(
            BlendFactor.SRC_ALPHA, BlendFactor.ONE,
            BlendFactor.ONE, BlendFactor.ZERO);

    protected static final BlendFunction LIGHTNING_REVERSE_TRANSPARENCY = new BlendFunction(
            BlendFactor.SRC_ALPHA, BlendFactor.ONE,
            BlendFactor.ONE, BlendFactor.ONE);

    private static final RenderPipeline SLASHBLADE_TRANSLUCENT_PIPELINE = translucentCullPipeline();
    private static final RenderPipeline SLASHBLADE_GLINT_PIPELINE = glintPipeline();
    private static final RenderPipeline SLASHBLADE_EMISSIVE_PIPELINE = emissivePipeline(LIGHTNING_ADDITIVE_TRANSPARENCY, true);
    private static final RenderPipeline SLASHBLADE_EMISSIVE_NO_CULL_PIPELINE = emissivePipeline(LIGHTNING_ADDITIVE_TRANSPARENCY, false);
    private static final RenderPipeline SLASHBLADE_EMISSIVE_REVERSE_PIPELINE = emissivePipeline(LIGHTNING_REVERSE_TRANSPARENCY, true);
    private static final RenderPipeline SLASHBLADE_CHARGE_PIPELINE = energySwirlPipeline();

    private static final Map<Identifier, RenderType> slashBladeBlendCache = new HashMap<>();
    private static final Map<Identifier, RenderType> slashBladeBlendColorWriteCache = new HashMap<>();
    private static final Map<Identifier, RenderType> slashBladeBlendLuminousCache = new HashMap<>();
    private static final int CHARGE_EFFECT_CACHE_MAX = 256;
    private static final Map<ChargeEffectKey, RenderType> chargeEffectCache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ChargeEffectKey, RenderType> eldest) {
            return size() > CHARGE_EFFECT_CACHE_MAX;
        }
    };
    private static final Map<Identifier, RenderType> luminousDepthWriteCache = new HashMap<>();
    private static final Map<Identifier, RenderType> reverseLuminousCache = new HashMap<>();

    public static RenderType getSlashBladeBlend(Identifier texture) {
        return slashBladeBlendCache.computeIfAbsent(texture, t -> {
            RenderPipeline pipeline = SLASHBLADE_TRANSLUCENT_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "ENTITIES_TRANSLUCENT");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();

            return RenderType.create("slashblade_blend_" + t, state);
        });
    }

    public static final RenderType SLASHBLADE_GLINT = BladeRenderState.getSlashBladeGlint();

    private static RenderType getSlashBladeGlint() {
        RenderPipeline pipeline = SLASHBLADE_GLINT_PIPELINE;

        IrisCompat.assignPipeline(pipeline, "ARMOR_GLINT");

        RenderSetup state = RenderSetup.builder(pipeline)
                .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                .setTextureTransform(ENTITY_GLINT_TEXTURING)
                .useOverlay()
                .createRenderSetup();

        return RenderType.create("slashblade_glint", state);
    }

    public static final RenderType SLASHBLADE_ITEM_GLINT = BladeRenderState.getSlashBladeItemGlint();

    private static RenderType getSlashBladeItemGlint() {
        RenderPipeline pipeline = SLASHBLADE_GLINT_PIPELINE;

        IrisCompat.assignPipeline(pipeline, "ARMOR_GLINT");

        RenderSetup state = RenderSetup.builder(pipeline)
                .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                .setTextureTransform(GLINT_TEXTURING)
                .useOverlay()
                .createRenderSetup();

        return RenderType.create("slashblade_glint", state);
    }

    public static RenderType getSlashBladeBlendColorWrite(Identifier texture) {
        return slashBladeBlendColorWriteCache.computeIfAbsent(texture, t -> {
            RenderPipeline pipeline = SLASHBLADE_EMISSIVE_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "EMISSIVE_ENTITIES");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();

            return RenderType.create("slashblade_blend_write_color_" + t, state);
        });
    }

    public static RenderType getSlashBladeBlendLuminous(Identifier texture) {
        return slashBladeBlendLuminousCache.computeIfAbsent(texture, t -> {
            RenderPipeline pipeline = SLASHBLADE_EMISSIVE_NO_CULL_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "EMISSIVE_ENTITIES");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();

            return RenderType.create("slashblade_blend_luminous_" + t, state);
        });
    }

    public static RenderType getChargeEffect(Identifier texture, float x, float y) {
        ChargeEffectKey key = new ChargeEffectKey(texture, x, y);
        return chargeEffectCache.computeIfAbsent(key, k -> {
            RenderPipeline pipeline = SLASHBLADE_CHARGE_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "ENTITIES");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", k.texture)
                    .setTextureTransform(new TextureTransform.OffsetTextureTransform(k.x, k.y))
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()
                    .createRenderSetup();

            return RenderType.create("slashblade_charge_effect_" + k.texture + "_" + k.x + "_" + k.y, state);
        });
    }

    public static RenderType getSlashBladeBlendLuminousDepthWrite(Identifier texture) {
        return luminousDepthWriteCache.computeIfAbsent(texture, t -> {
            RenderPipeline pipeline = SLASHBLADE_EMISSIVE_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "EMISSIVE_ENTITIES");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();

            return RenderType.create("slashblade_blend_luminous_depth_write_" + t, state);
        });
    }

    public static RenderType getSlashBladeBlendReverseLuminous(Identifier texture) {
        return reverseLuminousCache.computeIfAbsent(texture, t -> {
            RenderPipeline pipeline = SLASHBLADE_EMISSIVE_REVERSE_PIPELINE;

            IrisCompat.assignPipeline(pipeline, "EMISSIVE_ENTITIES");

            RenderSetup state = RenderSetup.builder(pipeline)
                    .withTexture("Sampler0", t)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();

            return RenderType.create("slashblade_blend_reverse_luminous_" + t, state);
        });
    }

    private static class ChargeEffectKey {
        final Identifier texture;
        final float x;
        final float y;

        ChargeEffectKey(Identifier texture, float x, float y) {
            this.texture = texture;
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ChargeEffectKey that = (ChargeEffectKey) o;
            return Float.compare(that.x, x) == 0 &&
                    Float.compare(that.y, y) == 0 &&
                    texture.equals(that.texture);
        }

        @Override
        public int hashCode() {
            int result = texture.hashCode();
            result = 31 * result + Float.floatToIntBits(x);
            result = 31 * result + Float.floatToIntBits(y);
            return result;
        }
    }
}
