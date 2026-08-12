package cn.ksmcbrigade.ydm.mixin;

import cn.ksmcbrigade.ydm.CommonClass;
import cn.ksmcbrigade.ydm.screens.DeathScreenWrapper;
import cn.ksmcbrigade.ydm.screens.DeathSplashScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public class GuiMixin {
    @Shadow
    private @Nullable Screen screen;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), index = 1, argsOnly = true)
    private Screen modifyScreen(Screen screen){
        if (screen instanceof DeathScreen deathScreen && !(screen instanceof DeathSplashScreen)) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && !(this.screen instanceof DeathScreen)) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(CommonClass.DEATH_SOUND, 1.0F, 1.0F));
                return new DeathSplashScreen(new DeathScreenWrapper(deathScreen));
            }
        }
        return screen;
    }
}
