package com.example.copycatschematicfix.mixin;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

/**
 * Repairs the OUTER Copycat BlockState after Create applies a StructureTransform.
 * Create can delegate TransformableBlock states to a custom transformer before
 * reaching vanilla BlockState.mirror(); some Copycat transformers leave directional
 * state properties unmirrored. This hook only corrects those properties.
 */
@Mixin(value = StructureTransform.class, remap = false)
public abstract class StructureTransformMixin {
    @Shadow(remap = false) public Mirror mirror;
    @Shadow(remap = false) public Rotation rotation;
    @Shadow(remap = false) public Axis rotationAxis;

    @Inject(
        method = "apply(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;",
        at = @At("RETURN"), cancellable = true, remap = false
    )
    private void copycatSchematicFix$correctMirroredOuterState(
        BlockState original, CallbackInfoReturnable<BlockState> cir
    ) {
        if (original == null || mirror == null || mirror == Mirror.NONE || !isCopycatBlock(original))
            return;

        BlockState transformed = cir.getReturnValue();
        if (transformed == null)
            return;

        // Keep all non-directional properties exactly as returned by Create.
        for (Property<?> property : original.getProperties()) {
            if (!(property instanceof DirectionProperty directionProperty)
                || !transformed.hasProperty(directionProperty))
                continue;

            Direction expected = mirror.mirror(original.getValue(directionProperty));
            // Create applies mirror first, then the StructureTransform rotation.
            if (rotation != null && rotationAxis != null) {
                for (int i = 0; i < rotation.ordinal(); i++)
                    expected = expected.getClockWise(rotationAxis);
            }

            if (transformed.getValue(directionProperty) != expected)
                transformed = setDirection(transformed, directionProperty, expected);
        }
        cir.setReturnValue(transformed);
    }

    private static boolean isCopycatBlock(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String namespace = id == null ? "" : id.getNamespace().toLowerCase(Locale.ROOT);
        String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        String className = state.getBlock().getClass().getName().toLowerCase(Locale.ROOT);
        return namespace.contains("copycat") || path.contains("copycat") || path.contains("copy_cat")
            || className.contains("copycat") || className.contains("copy_cat");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState setDirection(BlockState state, DirectionProperty property, Direction value) {
        return state.setValue((Property) property, value);
    }
}
