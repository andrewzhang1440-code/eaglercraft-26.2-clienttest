package net.minecraft.client.mods;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

public final class TitleParticles {
   private static final int COUNT = 85;
   private static final float[] X = new float[COUNT];
   private static final float[] Y = new float[COUNT];
   private static final float[] VX = new float[COUNT];
   private static final float[] VY = new float[COUNT];
   private static boolean initialized = false;
   private static long lastTimeMs = 0L;

   private TitleParticles() {
   }

   private static void init(final int width, final int height) {
      Random rng = new Random(2620L);
      for (int i = 0; i < COUNT; i++) {
         X[i] = rng.nextFloat() * Math.max(1, width);
         Y[i] = rng.nextFloat() * Math.max(1, height);
         double angle = rng.nextDouble() * Math.PI * 2.0;
         float speed = 10.0F + rng.nextFloat() * 16.0F;
         VX[i] = (float)(Math.cos(angle) * speed);
         VY[i] = (float)(Math.sin(angle) * speed);
      }
      lastTimeMs = Util.getMillis();
      initialized = true;
   }

   public static void render(final GuiGraphicsExtractor g, final int width, final int height, final int mouseX, final int mouseY) {
      if (!initialized) {
         init(width, height);
      }
      long now = Util.getMillis();
      float dt = Math.min(0.05F, Math.max(0.001F, (now - lastTimeMs) / 1000.0F));
      lastTimeMs = now;

      // Smooth deep slate-navy gradient backdrop
      g.fillGradient(0, 0, width, height, 0xFF080C16, 0xFF10182B);

      for (int i = 0; i < COUNT; i++) {
         X[i] += VX[i] * dt;
         Y[i] += VY[i] * dt;

         if (X[i] < 0) X[i] += width;
         if (X[i] > width) X[i] -= width;
         if (Y[i] < 0) Y[i] += height;
         if (Y[i] > height) Y[i] -= height;

         // Smooth sub-pixel positioned star dot (1x1 crisp core + soft 3x3 halo)
         g.pose().pushMatrix();
         g.pose().translate(X[i], Y[i]);
         g.fill(-1, -1, 2, 2, 0x1E66CCFF);
         g.fill(0, 0, 1, 1, 0xDDCCFFFF);
         g.pose().popMatrix();

         // Smooth continuous lines to nearby particles
         for (int j = i + 1; j < COUNT; j++) {
            float dx = X[j] - X[i];
            float dy = Y[j] - Y[i];
            float distSq = dx * dx + dy * dy;
            if (distSq < 5625.0F) { // 75px radius
               float dist = (float)Math.sqrt(distSq);
               int alpha = (int)((1.0F - dist / 75.0F) * 85.0F);
               drawSmoothLine(g, X[i], Y[i], dx, dy, dist, (alpha << 24) | 0x0055CCFF);
            }
         }

         // Smooth continuous line to mouse cursor
         float mdx = mouseX - X[i];
         float mdy = mouseY - Y[i];
         float mDistSq = mdx * mdx + mdy * mdy;
         if (mDistSq < 9025.0F) { // 95px radius
            float dist = (float)Math.sqrt(mDistSq);
            int alpha = (int)((1.0F - dist / 95.0F) * 130.0F);
            drawSmoothLine(g, X[i], Y[i], mdx, mdy, dist, (alpha << 24) | 0x0099FFFF);
         }
      }
   }

   private static void drawSmoothLine(final GuiGraphicsExtractor g, final float x0, final float y0, final float dx, final float dy, final float length, final int color) {
      if (length < 0.5F) return;
      float angle = (float)Math.atan2(dy, dx);
      g.pose().pushMatrix();
      g.pose().translate(x0 + 0.5F, y0 + 0.5F);
      g.pose().rotate(angle);
      g.fill(0, 0, (int)Math.ceil(length), 1, color);
      g.pose().popMatrix();
   }
}
