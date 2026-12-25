package net.minecraft.client.mods;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class ClientMods {
   public static boolean fullbright = true;
   public static boolean passwordHider = true;
   public static boolean armorHud = true;
   public static boolean potionHud = true;
   public static boolean keystrokesHud = true;

   private static boolean rshiftWasDown = false;

   private ClientMods() {
   }

   public static void onClientTick(final Minecraft mc) {
      if (mc.getWindow() == null || mc.gui == null) return;
      boolean rshiftDown = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
      if (rshiftDown && !rshiftWasDown && mc.gui.screen() == null && mc.player != null) {
         mc.gui.setScreen(new ModMenuScreen());
      }
      rshiftWasDown = rshiftDown;
   }

   public static @Nullable FormattedCharSequence formatChatPassword(final String text) {
      if (!passwordHider || text == null || text.isEmpty()) {
         return null;
      }
      String lower = text.toLowerCase();
      String[] prefixes = {"/login ", "/l ", "/register ", "/reg ", "/changepassword ", "/changepass ", "/cpw "};
      for (String prefix : prefixes) {
         if (lower.startsWith(prefix) && text.length() > prefix.length()) {
            String visible = text.substring(0, prefix.length());
            String masked = "*".repeat(text.length() - prefix.length());
            return FormattedCharSequence.forward(visible + masked, Style.EMPTY.withColor(ChatFormatting.AQUA));
         }
      }
      return null;
   }

   public static void renderHud(final Minecraft mc, final GuiGraphicsExtractor graphics) {
      Player player = mc.player;
      if (player == null) return;
      Font font = mc.font;
      int screenW = graphics.guiWidth();
      int screenH = graphics.guiHeight();

      // 1. Top-Left Client Watermark + FPS
      graphics.text(font, "Custom 26.2 Client | " + mc.getFps() + " FPS", 6, 6, 0xFF55FFFF, true);

      // 2. Armor HUD (right above the hotbar)
      if (armorHud) {
         EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
         int startX = screenW / 2 - 36;
         int y = screenH - 58;
         for (int i = 0; i < slots.length; i++) {
            ItemStack stack = player.getItemBySlot(slots[i]);
            if (!stack.isEmpty()) {
               int x = startX + i * 18;
               graphics.item(player, stack, x, y, i);
               graphics.itemDecorations(font, stack, x, y);
            }
         }
      }

      // 3. Potion Effects HUD (Left side)
      if (potionHud) {
         Collection<MobEffectInstance> effects = player.getActiveEffects();
         int py = screenH / 2 - (effects.size() * 6);
         for (MobEffectInstance effect : effects) {
            String name = Component.translatable(effect.getDescriptionId()).getString();
            int totalSec = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "**:**" : String.format("%d:%02d", totalSec / 60, totalSec % 60);
            String label = name + " " + time;
            graphics.fill(4, py - 2, 8 + font.width(label), py + 10, 0x70000000);
            graphics.text(font, label, 6, py, 0xFFFFFFFF, true);
            py += 13;
         }
      }

      // 4. Keystrokes HUD (Top-Right corner)
      if (keystrokesHud) {
         int baseX = screenW - 68;
         int baseY = 8;
         drawKey(graphics, font, "W", baseX + 22, baseY, 20, 20, mc.options.keyUp.isDown());
         drawKey(graphics, font, "A", baseX, baseY + 22, 20, 20, mc.options.keyLeft.isDown());
         drawKey(graphics, font, "S", baseX + 22, baseY + 22, 20, 20, mc.options.keyDown.isDown());
         drawKey(graphics, font, "D", baseX + 44, baseY + 22, 20, 20, mc.options.keyRight.isDown());
         drawKey(graphics, font, "LMB", baseX, baseY + 44, 30, 18, mc.options.keyAttack.isDown());
         drawKey(graphics, font, "RMB", baseX + 32, baseY + 44, 32, 18, mc.options.keyUse.isDown());
         drawKey(graphics, font, "SPACE", baseX, baseY + 64, 64, 16, mc.options.keyJump.isDown());
      }
   }

   private static void drawKey(final GuiGraphicsExtractor g, final Font font, final String label, final int x, final int y, final int w, final int h, final boolean down) {
      int bg = down ? 0xB0FFFFFF : 0x70000000;
      int fg = down ? 0xFF111111 : 0xFFFFFFFF;
      g.fill(x, y, x + w, y + h, bg);
      int tx = x + (w - font.width(label)) / 2;
      int ty = y + (h - 8) / 2;
      g.text(font, label, tx, ty, fg, !down);
   }
}
