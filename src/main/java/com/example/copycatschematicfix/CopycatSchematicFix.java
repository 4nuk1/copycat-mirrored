package com.example.copycatschematicfix;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CopycatSchematicFix.MOD_ID)
public final class CopycatSchematicFix {
    public static final String MOD_ID = "copycat_schematic_fix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public CopycatSchematicFix() {
        LOGGER.info("Copycat Schematic Fix 1.1.0 loaded.");
    }
}
