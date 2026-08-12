package cn.ksmcbrigade.ydm.mixin;

import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DeathScreen.class)
public interface DeathScreenAccessor {
    @Accessor("hardcore")
    boolean isHardcore();

    @Accessor("causeOfDeath")
    Component getCauseOfDeath();

    @Accessor("deathScore")
    Component getDeathScore();

    @Invoker("getClickedComponentStyleAt")
    Style invokeToGetClickedComponentStyleAt(int x);
}
