package com.example.politimdt;

import net.fabricmc.api.ModInitializer;

public final class PolitiMdtMod implements ModInitializer {
    public static final String MOD_ID = "politimdt";

    @Override
    public void onInitialize() {
        ModItems.init();
        MdtCommands.init();
        MdtState.init();
    }
}
