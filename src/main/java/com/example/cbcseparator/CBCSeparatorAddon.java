package com.example.cbcseparator;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CBCSeparatorAddon.MOD_ID)
public class CBCSeparatorAddon {

    public static final String MOD_ID = "cbcseparator";

    public CBCSeparatorAddon(IEventBus modEventBus) {
        SeparatorBlocks.register(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
