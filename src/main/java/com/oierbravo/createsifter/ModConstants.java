package com.oierbravo.createsifter;

import net.minecraft.resources.Identifier;

public class ModConstants {
    public static final String MODID = "createsifter";
    public static final String DISPLAY_NAME = "Create Sifter";
    public static Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static Identifier asResource() {
        return Identifier.fromNamespaceAndPath(MODID,"");
    }
}
