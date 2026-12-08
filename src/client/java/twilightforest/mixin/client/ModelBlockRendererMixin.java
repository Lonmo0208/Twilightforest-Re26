package twilightforest.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import twilightforest.client.model.block.LevelAwareBlockStateModel;

import java.util.List;

/**
 * Mixin to support level-aware block model variant selection.
 * The vanilla ModelBlockRenderer only calls collectParts(RandomSource, ...),
 * but models like NoiseVaryingModel, ForceFieldModel and GiantBlockModel need the
 * level/position to select the correct variant.
 * <p>
 * The call is <b>wrapped</b> rather than cancelled: 26.4's tesselateBlock does
 * "collect parts -> tesselate them -> clear cache" in one method, so cancelling
 * the method here would skip the actual rendering and make the block invisible.
 */
@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {

	@WrapOperation(
		method = "tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;collectParts(Lnet/minecraft/util/RandomSource;Ljava/util/List;)V"
		)
	)
	private void tf$useLevelAwareCollectParts(
		BlockStateModel model,
		RandomSource random,
		List<BlockStateModelPart> parts,
		Operation<Void> original,
		BlockQuadOutput output,
		float x, float y, float z,
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState blockState,
		BlockStateModel vanillaModel,
		long seed
	) {
		if (model instanceof LevelAwareBlockStateModel levelAwareModel) {
			// Use level-aware variant selection based on BlockPos / surroundings
			levelAwareModel.collectParts(level, pos, blockState, random, parts);
		} else {
			original.call(model, random, parts);
		}
	}
}
