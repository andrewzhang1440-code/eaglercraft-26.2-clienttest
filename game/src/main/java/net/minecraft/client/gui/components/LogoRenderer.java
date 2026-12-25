package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class LogoRenderer {
   public static final Identifier MINECRAFT_LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");
   public static final Identifier EASTER_EGG_LOGO = Identifier.withDefaultNamespace("textures/gui/title/minceraft.png");
   public static final Identifier MINECRAFT_EDITION = Identifier.withDefaultNamespace("textures/gui/title/edition.png");
   public static final int LOGO_WIDTH = 177;
   public static final int LOGO_HEIGHT = 68;
   public static final int DEFAULT_HEIGHT_OFFSET = 30;
   private final boolean keepLogoThroughFade;

   public LogoRenderer(final boolean keepLogoThroughFade) {
      this.keepLogoThroughFade = keepLogoThroughFade;
   }

   public void extractRenderState(final GuiGraphicsExtractor graphics, final int width, final float alpha) {
      this.extractRenderState(graphics, width, alpha, 30);
   }

   public void extractRenderState(final GuiGraphicsExtractor graphics, final int width, final float alpha, final int heightOffset) {
      int logoX = width / 2 - (LOGO_WIDTH / 2);
      float effectiveAlpha = this.keepLogoThroughFade ? 1.0F : alpha;
      int color = ARGB.white(effectiveAlpha);
      graphics.blit(
         RenderPipelines.GUI_TEXTURED, MINECRAFT_LOGO, logoX, heightOffset - 8, 0.0F, 0.0F, LOGO_WIDTH, LOGO_HEIGHT, LOGO_WIDTH, LOGO_HEIGHT, color
      );
   }

   public boolean keepLogoThroughFade() {
      return this.keepLogoThroughFade;
   }
}
