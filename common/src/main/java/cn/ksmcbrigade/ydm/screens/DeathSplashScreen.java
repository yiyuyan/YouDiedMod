package cn.ksmcbrigade.ydm.screens;

import cn.ksmcbrigade.ydm.Constants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

public class DeathSplashScreen extends DeathScreenWrapper {
    private static final Identifier TIMES_FONT = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "times");
    private static final Style ROOT_STYLE = Style.EMPTY.withFont(new FontDescription.Resource(TIMES_FONT));
    private final Component deathTitle;
    private final DeathScreenWrapper deathScreen;

    private long fadeInStart;
    private long fadeOutStart;
    private long fadeInMenuStart;
    private boolean showingMenu;

    public DeathSplashScreen(DeathScreenWrapper deathScreen) {
        super(deathScreen);
        this.deathScreen = deathScreen;
        this.deathTitle = Component.translatable("you_died.death").setStyle(ROOT_STYLE);
        this.condition = () -> showingMenu;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        long now = Util.getMillis();

        if (fadeInStart == 0L) {
            fadeInStart = now;
        }
        if (fadeOutStart == 0L && fadeInStart + 4000 < now) {
            fadeOutStart = now;
        }
        if (fadeInMenuStart == 0L && fadeInStart + 5300 < now) {
            fadeInMenuStart = now;
            showingMenu = true;
        }

        float zoomIn = Mth.clamp((now - fadeInStart) / 5500.0F, 0.0F, 1.0F);

        float fadeIn = 0;
        float fadeInText = 0;

        if (fadeOutStart == 0L) {
            float fIn = (now - fadeInStart) / 1000.0F;
            fadeIn = Mth.clamp(fIn, 0.0F, 1.0F);
            fadeInText = Mth.clamp(fIn - 0.5F, 0.0F, 1.0F);
        }

        if (fadeOutStart > 0 && fadeInMenuStart == 0L) {
            float fOut = (now - fadeOutStart) / 1000.0F;
            fadeIn = Mth.clamp(1.0F - fOut, 0.0F, 1.0F);
            fadeInText = Mth.clamp(1.3F - fOut, 0.0F, 1.0F);
        }

        if (showingMenu) {
            float fOut = (now - fadeInMenuStart) / 1000.0F;
            fadeIn = Mth.clamp(fOut, 0.0F, 1.0F);
        }

       // GlStateManager._enableBlend();
        //GL11.glBlendFunc(770,771);
        //RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        //RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, fadeIn);

        for (GuiEventListener guieventlistener : deathScreen.children()) {
            if (guieventlistener instanceof AbstractWidget) {
                ((AbstractWidget) guieventlistener).setAlpha(fadeIn);
            }
        }
        deathScreen.setAlpha(fadeIn);

        if (!showingMenu) {
            float centerY = this.height / 2f;
            guiGraphics.fillGradient( 0, (int) centerY - 45, this.width, (int) centerY - 25, 0x00000000, 0xea000000);
            guiGraphics.fill(0, (int) centerY - 25, this.width, (int) centerY + 25, 0xea000000);
            guiGraphics.fillGradient( 0, (int) centerY + 25, this.width, (int) centerY + 45, 0xea000000, 0x00000000);

            float w = font.getSplitter().stringWidth(deathTitle.getVisualOrderText()) - 1;
            float x = (this.width / 2f) - (w / 2f);
            float y = (this.height / 2f) + 2;

            float scaleZoom = Mth.lerp(zoomIn, 0F, 0.4F);
            float scale = 2.6F + scaleZoom;

            //guiGraphics.pose().pushPose();
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x + (w / 2f), y);
            guiGraphics.pose().scale(scale, scale);

            int l = Mth.ceil(fadeInText * 255.0F) << 24;
            if ((l & 0xfc000000) != 0) {
                guiGraphics.text(font, deathTitle, (int) -(w/2f), -(font.lineHeight / 4), 0x008a0001 | l, false);
            }
            //guiGraphics.pose().popPose();
            guiGraphics.pose().popMatrix();
        } else {
            int l = Mth.ceil(fadeIn * 255.0F) << 24;
            if ((l & 0xfc000000) != 0) {
                deathScreen.extractRenderState(guiGraphics, pMouseX, pMouseY, pPartialTick);
            }
        }
    }
}
