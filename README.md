# Copycat Schematic Fix

Addon for Minecraft 1.21.1 / NeoForge 21.1.x / Create 6.0.x.

## What it patches

Create's `StructureTransform.apply(BlockEntity)` is used while Create loads a rotated or mirrored schematic. Create and Copycats+ block entities that implement `TransformableBlockEntity` (or register a Create block-entity transformer) are already handled by Create. This mod deliberately leaves those implementations alone and adds a conservative fallback for addon copycat block entities that do not implement that interface but expose a single material `BlockState` through common getter/setter names or a direct material field. The initial compatibility targets are the common addon pattern used by Copycat add-ons; actual coverage depends on the internal implementation of each add-on block entity.

This avoids changing ordinary non-copycat block entities and avoids transforming Create/Copycats+ materials twice.

## Build

Requires JDK 21 and internet access for Gradle/NeoForge/Create dependencies.

```bash
gradle build --no-daemon
```

The jar is produced in `build/libs/`. GitHub Actions builds it automatically on push, pull request, or manual workflow dispatch.

## Compatibility notes

The modpack logs supplied alongside the project show Create 6.0.10, Copycats+ 3.0.9, Copycat Lamp, Copycats+ Additions, and Copycat Shapes. The patch is designed to avoid double-processing Copycats+ and to catch simple addon copycats whose material is stored as one `BlockState`. Each addon still needs an in-game check because a mod can store its material in a custom format.

## Important scope note

Multi-part addon copycats which store several materials in custom spatial slots need their own transform implementation to remap those slots. The generic fallback only rotates/mirrors a single exposed material state; it does not guess the geometry of proprietary multi-part storage formats. Create and Copycats+ native multi-state blocks continue to use their own transformation handlers.
