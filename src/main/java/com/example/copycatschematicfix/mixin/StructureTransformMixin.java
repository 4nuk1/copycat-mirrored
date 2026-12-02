package com.example.copycatschematicfix.mixin;

import com.example.copycatschematicfix.CopycatSchematicFix;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StructureTransform.class, remap = false)
public abstract class StructureTransformMixin {
    @Inject(method = "apply(Lnet/minecraft/world/level/block/entity/BlockEntity;)V", at = @At("TAIL"), remap = false)
    private void copycatSchematicFix$transformAddonMaterial(BlockEntity blockEntity, CallbackInfo ci) {
        if (blockEntity == null || blockEntity.isRemoved()) return;

        // Create and Copycats+ already implement the official transformation contract.
        // Never run the fallback on those BEs, otherwise their material would be transformed twice.
        if (implementsCreateTransformable(blockEntity)) return;
        if (MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.get(blockEntity.getType()) != null) return;
        if (!looksLikeCopycat(blockEntity)) return;

        try {
            CopycatMaterialAccess.transform(blockEntity, (StructureTransform) (Object) this);
        } catch (Throwable error) {
            CopycatSchematicFix.LOGGER.warn("Could not transform addon copycat material for {}. The block itself was left untouched.",
                    blockEntity.getType(), error);
        }
    }

    private static boolean implementsCreateTransformable(BlockEntity be) {
        for (Class<?> type : be.getClass().getInterfaces()) {
            if (type.getName().equals("com.simibubi.create.api.contraption.transformable.TransformableBlockEntity")) return true;
        }
        for (Class<?> type = be.getClass().getSuperclass(); type != null; type = type.getSuperclass()) {
            for (Class<?> iface : type.getInterfaces()) {
                if (iface.getName().equals("com.simibubi.create.api.contraption.transformable.TransformableBlockEntity")) return true;
            }
        }
        return false;
    }

    private static boolean looksLikeCopycat(BlockEntity be) {
        String className = be.getClass().getName().toLowerCase(java.util.Locale.ROOT);
        String typeName = String.valueOf(be.getType()).toLowerCase(java.util.Locale.ROOT);
        String blockName = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()))
                .toLowerCase(java.util.Locale.ROOT);
        return className.contains("copycat") || className.contains("copy_cat")
                || typeName.contains("copycat") || typeName.contains("copy_cat")
                || blockName.contains("copycat") || blockName.contains("copy_cat");
    }
}
