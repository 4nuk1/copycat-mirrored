package com.example.copycatschematicfix.mixin;

import com.example.copycatschematicfix.CopycatSchematicFix;
import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

/** Best-effort bridge for addon copycats which store a single material BlockState
 * but do not implement Create's TransformableBlockEntity interface. */
final class CopycatMaterialAccess {
    private static final String[] GETTERS = {"getMaterial", "getMaterialState", "getCopycatMaterial", "getDisplayedState"};
    private static final String[] SETTERS = {"setMaterial", "setMaterialState", "setCopycatMaterial", "setDisplayedState"};
    private static final String[] FIELDS = {"material", "materialState", "copycatMaterial", "displayedState", "materialBlockState"};

    private CopycatMaterialAccess() {}

    static void transform(BlockEntity be, StructureTransform transform) {
        Method getter = findNoArgStateMethod(be.getClass(), GETTERS);
        if (getter != null) {
            try {
                getter.setAccessible(true);
                Object value = getter.invoke(be);
                if (value instanceof BlockState oldState) {
                    BlockState newState = transform.apply(oldState);
                    if (newState != oldState && !newState.equals(oldState)) {
                        Method setter = findStateSetter(be.getClass(), SETTERS);
                        if (setter != null) {
                            setter.setAccessible(true);
                            setter.invoke(be, newState);
                            notifyChanged(be);
                            return;
                        }
                    } else {
                        return;
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                CopycatSchematicFix.LOGGER.debug("Getter/setter fallback failed for {}", be.getClass().getName(), e);
            }
        }

        // Some small addon implementations expose no public API but keep the material
        // as a direct BlockState field. Only fields with known material-like names are touched.
        for (Class<?> type = be.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != BlockState.class) continue;
                if (!isMaterialField(field.getName())) continue;
                try {
                    field.setAccessible(true);
                    BlockState oldState = (BlockState) field.get(be);
                    if (oldState == null) continue;
                    BlockState newState = transform.apply(oldState);
                    if (newState != oldState && !newState.equals(oldState)) {
                        field.set(be, newState);
                        notifyChanged(be);
                    }
                    return;
                } catch (ReflectiveOperationException | RuntimeException e) {
                    CopycatSchematicFix.LOGGER.debug("Field fallback failed for {}.{}", type.getName(), field.getName(), e);
                }
            }
        }
    }

    private static boolean isMaterialField(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        for (String candidate : FIELDS) if (n.equals(candidate.toLowerCase(Locale.ROOT))) return true;
        return false;
    }

    private static Method findNoArgStateMethod(Class<?> type, String[] names) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (String name : names) {
                try {
                    Method method = current.getDeclaredMethod(name);
                    if (method.getReturnType() == BlockState.class && method.getParameterCount() == 0) return method;
                } catch (NoSuchMethodException ignored) { }
            }
        }
        return null;
    }

    private static Method findStateSetter(Class<?> type, String[] names) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (String name : names) {
                try {
                    Method method = current.getDeclaredMethod(name, BlockState.class);
                    if (method.getReturnType() == void.class || method.getReturnType() == BlockEntity.class) return method;
                } catch (NoSuchMethodException ignored) { }
            }
        }
        return null;
    }

    private static void notifyChanged(BlockEntity be) {
        be.setChanged();
        invokeOptional(be, "notifyUpdate");
        invokeOptional(be, "requestModelDataUpdate");
    }

    private static void invokeOptional(Object target, String name) {
        try {
            Method method = target.getClass().getMethod(name);
            if (method.getParameterCount() == 0) method.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }
}
