package com.onlytp.onlytpmod.config;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

/** Mode enum the Fabric configuration screen can translate; the NeoForge side has its own twin. */
public enum FcapMode implements TranslatableEnum {
    allow_tp_only,
    block_non_tp,
    both,
    disabled;

    @Override
    public Component getTranslatedName() {
        return Component.translatable("gui.onlytp.mode." + name());
    }
}
