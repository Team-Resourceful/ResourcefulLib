package com.teamresourceful.resourcefullib.mixins.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.teamresourceful.resourcefullib.client.fabric.BlockOutlineRenderStateExtension;
import com.teamresourceful.resourcefullib.client.highlights.HighlightHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Shadow
    @Final
    private GameRenderer gameRenderer;

    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
    public void onRenderHitOutline(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            LevelRenderState levelRenderState,
            CallbackInfo ci
    ) {
        var state = levelRenderState.blockOutlineRenderState;
        //noinspection ConstantValue
        if ((Object) state instanceof BlockOutlineRenderStateExtension extension) {
            var vec3 = levelRenderState.cameraRenderState.pos;
            var highlight = extension.resourcefullib$getHighlight();
            if (HighlightHandler.canRender(highlight)) {
                if (state.highContrast()) {
                    HighlightHandler.onBlockHighlight(
                            vec3,
                            poseStack,
                            state.pos(),
                            highlight,
                            submitNodeCollector,
                            RenderTypes.lines(),
                            CommonColors.HIGH_CONTRAST_DIAMOND,
                            7f
                    );
                }

                RenderType blockOutlineRenderType;
                if (state.highContrast()) {
                    blockOutlineRenderType = RenderTypes.linesDepthBias();
                } else if (this.gameRenderer.useImprovedTransparency()) {
                    blockOutlineRenderType = RenderTypes.linesTranslucentNoDepthWrite();
                } else {
                    blockOutlineRenderType = RenderTypes.linesTranslucent();
                }

                HighlightHandler.onBlockHighlight(
                        vec3,
                        poseStack,
                        state.pos(),
                        highlight,
                        submitNodeCollector,
                        blockOutlineRenderType,
                        state.highContrast() ? CommonColors.HIGH_CONTRAST_DIAMOND : ARGB.black(102),
                        Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth
                );
                ci.cancel();
            }
        }
    }
}
