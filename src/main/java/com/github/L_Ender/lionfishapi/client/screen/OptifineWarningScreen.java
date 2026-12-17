package com.github.L_Ender.lionfishapi.client.screen;

import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class OptifineWarningScreen extends Screen {
   private final Screen lastScreen;
   private int ticksUntilEnable = 160;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private MultiLineLabel xenonsuggestions = MultiLineLabel.EMPTY;
   private MultiLineLabel oculussuggestions = MultiLineLabel.EMPTY;
   private static final Component text = Component.translatable("gui.lionfishapi.optifine.message");
   private static final MutableComponent xenonurl = Component.translatable("gui.lionfishapi.optifine.xenonsuggestions")
      .withStyle(
         style -> style.withColor(ChatFormatting.GREEN)
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://modrinth.com/mod/xenon-forge")))
      );
   private static final MutableComponent oculusurl = Component.translatable("gui.lionfishapi.optifine.oculussuggestions")
      .withStyle(
         style -> style.withColor(ChatFormatting.GREEN)
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://modrinth.com/mod/oculus")))
      );
   private Button exitButton;

   public OptifineWarningScreen(Screen screen) {
      super(Component.translatable("gui.lionfishapi.optifine.title"));
      this.lastScreen = screen;
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), text);
   }

   @Override
   protected void init() {
      super.init();
      this.exitButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_PROCEED, pressed -> Minecraft.getInstance().setScreenAndShow(this.lastScreen))
            .bounds(this.width / 2 - 75, this.height * 3 / 4, 150, 20)
            .build()
      );
      this.exitButton.active = true;
      this.message = MultiLineLabel.create(this.font, text, this.width - 25);
      this.xenonsuggestions = MultiLineLabel.create(this.font, xenonurl, this.width - 35);
      this.oculussuggestions = MultiLineLabel.create(this.font, oculusurl, this.width - 45);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics) {
      super.extractRenderState(graphics);
      graphics.centeredText(this.font, this.title, this.width / 2, 30, 0xFFFFFFFF);
      ActiveTextCollector textCollector = graphics.textRenderer();
      this.message.visitLines(TextAlignment.CENTER, this.width / 2, 70, 9, textCollector);
      this.xenonsuggestions.visitLines(TextAlignment.CENTER, this.width / 2, 120, 9, textCollector);
      this.oculussuggestions.visitLines(TextAlignment.CENTER, this.width / 2, 160, 9, textCollector);
   }

   @Override
   public void tick() {
      super.tick();
      if (--this.ticksUntilEnable <= 0) {
         this.exitButton.active = true;
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return this.ticksUntilEnable <= 0;
   }

   @Override
   public void onClose() {
      Minecraft.getInstance().setScreenAndShow(this.lastScreen);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(this.font, (int) event.x(), (int) event.y());
      this.xenonsuggestions.visitLines(TextAlignment.CENTER, this.width / 2, 120, 9, finder);
      this.oculussuggestions.visitLines(TextAlignment.CENTER, this.width / 2, 160, 9, finder);
      Style style = finder.result();
      if (style != null && style.getClickEvent() != null) {
         defaultHandleClickEvent(style.getClickEvent(), Minecraft.getInstance(), this);
         return true;
      }
      return super.mouseClicked(event, doubleClick);
   }
}
