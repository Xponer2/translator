/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.mixin;

import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 1.21's SectionCompiler.compile shape in 1.20.6's rebuild task (its mixins land here: a W row): the layers' builders
 * kept in a map (a local a mod captures: fabric's indigo) and begun by getOrBeginLayer (1.21's method, which a mod's
 * renderer calls); the rest 1.20.6's own steps, in its order.
 */
@Mixin(value = SectionRenderDispatcher.RenderSection.RebuildTask.class, priority = 500)
abstract class RebuildTaskCompileMixin {
    @Shadow
    @Final
    SectionRenderDispatcher.RenderSection this$1;

    @Shadow
    public RenderChunkRegion region;

    @Shadow
    @Final
    public List<AddSectionGeometryEvent.AdditionalSectionRenderer> additionalRenderers;

    @Shadow
    private <E extends BlockEntity> void handleBlockEntity(SectionRenderDispatcher.RenderSection.RebuildTask.CompileResults results, E blockEntity) {
        throw new AssertionError();
    }

    /** a rebuilt section's compiled state set through 1.21's setCompiled (RenderSectionCompiledMixin: physics-mod's point) */
    @org.spongepowered.asm.mixin.injection.Redirect(method = "lambda$doTask$1", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Ljava/util/concurrent/atomic/AtomicReference;set(Ljava/lang/Object;)V"))
    private void ladder$setCompiled(java.util.concurrent.atomic.AtomicReference<?> compiled, Object section) {
        ((ladder.rung1206.render.RenderSectionAdded) (Object) this.this$1).setCompiled((SectionRenderDispatcher.CompiledSection) section);
    }

    /** (setCompiled resets the cancel count itself) */
    @org.spongepowered.asm.mixin.injection.Redirect(method = "lambda$doTask$1", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Ljava/util/concurrent/atomic/AtomicInteger;set(I)V"))
    private void ladder$cancelCountInSetCompiled(java.util.concurrent.atomic.AtomicInteger count, int value) {
    }

    /** (setCompiled tells the level renderer itself) */
    @org.spongepowered.asm.mixin.injection.Redirect(method = "lambda$doTask$1", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;addRecentlyCompiledSection(Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection;)V"))
    private void ladder$recentInSetCompiled(net.minecraft.client.renderer.LevelRenderer renderer, SectionRenderDispatcher.RenderSection section) {
    }

    /** 1.21's getOrBeginLayer(map, pack, type): the type's builder, begun the first time */
    BufferBuilder getOrBeginLayer(Map<RenderType, BufferBuilder> map, SectionBufferBuilderPack pack, RenderType type) {
        BufferBuilder builder = map.get(type);
        if (builder == null) {
            builder = pack.builder(type);
            this.this$1.beginLayer(builder);
            map.put(type, builder);
        }
        return builder;
    }

    /**
     * @author ladder
     * @reason 1.21's shape of a section's compile (the layers' map, getOrBeginLayer: the mods' points), 1.20.6's steps
     */
    @Overwrite
    private SectionRenderDispatcher.RenderSection.RebuildTask.CompileResults compile(float x, float y, float z, SectionBufferBuilderPack pack) {
        SectionRenderDispatcher.RenderSection.RebuildTask.CompileResults results = new SectionRenderDispatcher.RenderSection.RebuildTask.CompileResults();
        BlockPos from = this.this$1.getOrigin().immutable();
        BlockPos to = from.offset(15, 15, 15);
        VisGraph visgraph = new VisGraph();
        RenderChunkRegion region = this.region;
        this.region = null;
        PoseStack posestack = new PoseStack();
        if (region != null) {
            ModelBlockRenderer.enableCaching();
            Map<RenderType, BufferBuilder> map = new Reference2ObjectArrayMap<>(RenderType.chunkBufferLayers().size());
            RandomSource random = RandomSource.create();
            BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
            for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
                BlockState state = region.getBlockState(pos);
                if (state.isSolidRender(region, pos)) {
                    visgraph.setOpaque(pos);
                }
                if (state.hasBlockEntity()) {
                    BlockEntity blockEntity = region.getBlockEntity(pos);
                    if (blockEntity != null) {
                        this.handleBlockEntity(results, blockEntity);
                    }
                }
                FluidState fluid = state.getFluidState();
                if (!fluid.isEmpty()) {
                    RenderType type = ItemBlockRenderTypes.getRenderLayer(fluid);
                    BufferBuilder builder = this.getOrBeginLayer(map, pack, type);
                    dispatcher.renderLiquid(pos, region, builder, state, fluid);
                }
                if (state.getRenderShape() != RenderShape.INVISIBLE) {
                    BakedModel model = dispatcher.getBlockModel(state);
                    ModelData data = region.getModelData(pos);
                    data = model.getModelData(region, pos, state, data);
                    random.setSeed(state.getSeed(pos));
                    for (RenderType type : model.getRenderTypes(state, random, data)) {
                        BufferBuilder builder = this.getOrBeginLayer(map, pack, type);
                        posestack.pushPose();
                        posestack.translate((float) (pos.getX() & 15), (float) (pos.getY() & 15), (float) (pos.getZ() & 15));
                        dispatcher.renderBatched(state, pos, region, posestack, builder, true, random, data, type);
                        posestack.popPose();
                    }
                }
            }
            net.neoforged.neoforge.client.ClientHooks.addAdditionalGeometry(this.additionalRenderers, type -> this.getOrBeginLayer(map, pack, type), region,
                    posestack);
            BufferBuilder translucent = map.get(RenderType.translucent());
            if (translucent != null && !translucent.isCurrentBatchEmpty()) {
                translucent.setQuadSorting(VertexSorting.byDistance(x - (float) from.getX(), y - (float) from.getY(), z - (float) from.getZ()));
                results.transparencyState = translucent.getSortState();
            }
            for (Map.Entry<RenderType, BufferBuilder> layer : map.entrySet()) {
                BufferBuilder.RenderedBuffer rendered = layer.getValue().endOrDiscardIfEmpty();
                if (rendered != null) {
                    results.renderedLayers.put(layer.getKey(), rendered);
                }
            }
            ModelBlockRenderer.clearCache();
        }
        results.visibilitySet = visgraph.resolve();
        return results;
    }
}
