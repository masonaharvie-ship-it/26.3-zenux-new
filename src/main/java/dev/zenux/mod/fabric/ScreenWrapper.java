package dev.zenux.mod.fabric;

import dev.zenux.mod.api.UiScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ScreenWrapper extends Screen {
   public final UiScreen ui;
   private boolean closed = false;

   public ScreenWrapper(UiScreen ui) {
      super(Component.literal(ui.title()));
      this.ui = ui;
   }

   protected void init() {
      this.ui.init(this.width, this.height);
      // 26.3 only sends typed letters after a screen asks for them
      org.lwjgl.sdl.SDLKeyboard.SDL_StartTextInput(Minecraft.getInstance().getWindow().handle());
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
      this.ui.render(new McGfx(g), mouseX, mouseY, delta);
      if (this.ui.closeDone() && Minecraft.getInstance().gui.screen() == this) {
         Minecraft.getInstance().gui.setScreen(null);
      }
   }

   public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
   }

   public boolean isPauseScreen() {
      return this.ui.pausesGame();
   }

   public void tick() {
      this.ui.tick();
   }

   // the mod's own screens expect the old key and mouse numbers, so translate them
   private static int key(int k) {
      if (k == InputConstants.KEY_ESCAPE) return 256;
      if (k == InputConstants.KEY_RETURN) return 257;
      if (k == InputConstants.KEY_TAB) return 258;
      if (k == InputConstants.KEY_BACKSPACE) return 259;
      if (k == InputConstants.KEY_DELETE) return 261;
      if (k == InputConstants.KEY_RIGHT) return 262;
      if (k == InputConstants.KEY_LEFT) return 263;
      if (k == InputConstants.KEY_DOWN) return 264;
      if (k == InputConstants.KEY_UP) return 265;
      if (k == InputConstants.KEY_HOME) return 268;
      if (k == InputConstants.KEY_END) return 269;
      if (k == InputConstants.KEY_NUMPADENTER) return 335;
      if (k == InputConstants.KEY_A) return 65;
      if (k == InputConstants.KEY_C) return 67;
      if (k == InputConstants.KEY_V) return 86;
      if (k == InputConstants.KEY_X) return 88;
      return -1;
   }

   private static int button(int b) {
      if (b == InputConstants.MOUSE_BUTTON_LEFT) return 0;
      if (b == InputConstants.MOUSE_BUTTON_RIGHT) return 1;
      if (b == InputConstants.MOUSE_BUTTON_MIDDLE) return 2;
      return b;
   }

   public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
      return this.ui.isClosing() ? true : this.ui.mouseClicked(e.x(), e.y(), button(e.button()));
   }

   public boolean mouseReleased(MouseButtonEvent e) {
      return this.ui.isClosing() ? true : this.ui.mouseReleased(e.x(), e.y(), button(e.button()));
   }

   public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
      return this.ui.isClosing() ? true : this.ui.mouseDragged(e.x(), e.y(), button(e.button()), dx, dy);
   }

   public boolean mouseScrolled(double x, double y, double h, double v) {
      return this.ui.isClosing() ? true : this.ui.mouseScrolled(x, y, v);
   }

   public boolean keyPressed(KeyEvent e) {
      if (this.ui.isClosing()) {
         return true;
      } else if (this.ui.keyPressed(key(e.key()), (e.hasShiftDown() ? 1 : 0) | (e.hasControlDown() ? 2 : 0))) {
         return true;
      } else if (e.key() == InputConstants.KEY_ESCAPE && this.ui.closeOnEscape()) {
         this.onClose();
         return true;
      } else {
         return false;
      }
   }

   public boolean charTyped(CharacterEvent e) {
      if (this.ui.isClosing()) {
         return true;
      } else {
         String s = e.codepointAsString();
         boolean any = false;

         for (char c : s.toCharArray()) {
            any |= this.ui.charTyped(c);
         }

         return any;
      }
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public void onClose() {
      if (this.ui.closeMillis() > 0 && !this.ui.closeDone()) {
         this.ui.beginClose();
      } else {
         Minecraft.getInstance().gui.setScreen(null);
      }
   }

   public void removed() {
      org.lwjgl.sdl.SDLKeyboard.SDL_StopTextInput(Minecraft.getInstance().getWindow().handle());
      if (!this.closed) {
         this.closed = true;
         this.ui.onClose();
      }
   }
}
