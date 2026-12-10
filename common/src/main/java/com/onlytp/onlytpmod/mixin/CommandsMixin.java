package com.onlytp.onlytpmod.mixin;

import com.onlytp.onlytpmod.event.CommandLogic;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Intercepts every parsed command right before it runs, which is the one point both loaders share. */
@Mixin(Commands.class)
public class CommandsMixin {

    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private static void onlytp$interceptCommand(CommandSourceStack source, ParseBox.Result result, String command,
                                                CallbackInfo ci) {
        if (CommandLogic.shouldCancel(source, command)) {
            ci.cancel();
        }
    }
}
