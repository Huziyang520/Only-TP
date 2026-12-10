package com.onlytp.onlytpmod;

import com.camelot.notice.JoinNotice;
import com.onlytp.onlytpmod.config.OnlyTPConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.net.URI;

/** Points players at AvalonBase, whose screen replaces the plain loader one. */
public final class ConfigNotice {

    private static final String DOWNLOAD_URL = "https://www.curseforge.com/minecraft/mc-mods/avalonbase";

    private ConfigNotice() {
    }

    public static void show(Player player) {
        if (AvalonLink.isAvalonLoaded()) {
            return;
        }
        JoinNotice.show(player, OnlyTPConfig.CLIENT, "show_tips",
                Component.translatable("message.onlytp.notice_config_ui", link()));
    }

    private static Component link() {
        return Component.literal(DOWNLOAD_URL).withStyle(style -> style
                .withClickEvent(new ClickEvent.OpenUrl(URI.create(DOWNLOAD_URL)))
                .withUnderlined(true)
                .withColor(ChatFormatting.AQUA));
    }
}
