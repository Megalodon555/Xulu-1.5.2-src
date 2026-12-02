package com.elementars.eclient.gui.font;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class XFontRenderer extends FontRenderer {
   public final Random fontRandom = new Random();
   private final Color[] customColorCodes = new Color[256];
   private final int[] colorCode = new int[32];
   private XFont font;
   private XFont boldFont;
   private XFont italicFont;
   private XFont boldItalicFont;
   private String colorcodeIdentifiers = "0123456789abcdefklmnor";
   private boolean bidi;

   public XFontRenderer(Font font, boolean antiAlias, int charOffset) {
      super(Minecraft.getMinecraft().gameSettings, new ResourceLocation("textures/font/ascii.png"), Minecraft.getMinecraft().getTextureManager(), false);
      this.setFont(font, antiAlias, charOffset);
      this.customColorCodes[113] = new Color(0, 90, 163);
      this.colorcodeIdentifiers = this.setupColorcodeIdentifier();
      this.setupMinecraftColorcodes();
      this.FONT_HEIGHT = this.getHeight();
   }

   public int drawString(String s, float x, float y, int color) {
      return this.drawString(s, x, y, color, false);
   }

   public void drawStringWithShadow(String s, int x, int y, int color) {
      this.drawString(s, x + 0.75F, y + 0.75F, color, true);
      this.drawString(s, x, y, color, false);
   }

   public void drawCenteredString(String s, int x, int y, int color, boolean shadow) {
      if (shadow) {
         this.drawStringWithShadow(s, x - this.getStringWidth(s) / 2, y, color);
      } else {
         this.drawString(s, x - this.getStringWidth(s) / 2, y, color);
      }
   }

   public void drawCenteredStringXY(String s, int x, int y, int color, boolean shadow) {
      this.drawCenteredString(s, x, y - this.getHeight() / 2, color, shadow);
   }

   public void drawCenteredString(String s, int x, int y, int color) {
      this.drawStringWithShadow(s, x - this.getStringWidth(s) / 2, y, color);
   }

   public int drawString(String text, float x, float y, int color, boolean shadow) {
      int result = 0;
      String[] lines = text.split("\n");

      for (int i = 0; i < lines.length; i++) {
         result = this.drawLine(lines[i], x, y + i * this.getHeight(), color, shadow);
      }

      return result;
   }

   private int drawLine(String text, float x, float y, int color, boolean shadow) {
      if (text == null) {
         return 0;
      } else {
         GL11.glPushMatrix();
         GL11.glTranslated(x - 1.5, y + 0.5, 0.0);
         boolean wasBlend = GL11.glGetBoolean(3042);
         GlStateManager.enableAlpha();
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3553);
         if ((color & -67108864) == 0) {
            color |= -16777216;
         }

         float red = (color >> 16 & 0xFF) / 255.0F;
         float green = (color >> 8 & 0xFF) / 255.0F;
         float blue = (color & 0xFF) / 255.0F;
         float alpha = (color >> 24 & 0xFF) / 255.0F;
         Color c = new Color(red, green, blue, alpha);
         if (text.contains("§")) {
            String[] parts = text.split("§");
            Color currentColor = c;
            XFont currentFont = this.font;
            int width = 0;
            boolean randomCase = false;
            boolean bold = false;
            boolean italic = false;
            boolean strikethrough = false;
            boolean underline = false;

            for (int index = 0; index < parts.length; index++) {
               if (parts[index].length() > 0) {
                  if (index == 0) {
                     currentFont.drawString(parts[index], width, 0.0, currentColor, shadow);
                     width += currentFont.getStringWidth(parts[index]);
                  } else {
                     String words = parts[index].substring(1);
                     char type = parts[index].charAt(0);
                     int colorIndex = this.colorcodeIdentifiers.indexOf(type);
                     if (colorIndex != -1) {
                        if (colorIndex < 16) {
                           int colorcode = this.colorCode[colorIndex];
                           currentColor = this.getColor(colorcode, alpha);
                           bold = false;
                           italic = false;
                           randomCase = false;
                           underline = false;
                           strikethrough = false;
                        } else if (colorIndex == 16) {
                           randomCase = true;
                        } else if (colorIndex == 17) {
                           bold = true;
                        } else if (colorIndex == 18) {
                           strikethrough = true;
                        } else if (colorIndex == 19) {
                           underline = true;
                        } else if (colorIndex == 20) {
                           italic = true;
                        } else if (colorIndex == 21) {
                           bold = false;
                           italic = false;
                           randomCase = false;
                           underline = false;
                           strikethrough = false;
                           currentColor = c;
                        } else if (colorIndex > 21) {
                           Color customColor = this.customColorCodes[type];
                           currentColor = new Color(customColor.getRed() / 255.0F, customColor.getGreen() / 255.0F, customColor.getBlue() / 255.0F, alpha);
                        }
                     }

                     if (bold && italic) {
                        this.boldItalicFont.drawString(randomCase ? this.toRandom(currentFont, words) : words, width, 0.0, currentColor, shadow);
                        currentFont = this.boldItalicFont;
                     } else if (bold) {
                        this.boldFont.drawString(randomCase ? this.toRandom(currentFont, words) : words, width, 0.0, currentColor, shadow);
                        currentFont = this.boldFont;
                     } else if (italic) {
                        this.italicFont.drawString(randomCase ? this.toRandom(currentFont, words) : words, width, 0.0, currentColor, shadow);
                        currentFont = this.italicFont;
                     } else {
                        this.font.drawString(randomCase ? this.toRandom(currentFont, words) : words, width, 0.0, currentColor, shadow);
                        currentFont = this.font;
                     }

                     float u = this.font.getHeight() / 16.0F;
                     int h = currentFont.getStringHeight(words);
                     if (strikethrough) {
                        this.drawLine(width / 2.0 + 1.0, h / 3, (width + currentFont.getStringWidth(words)) / 2.0 + 1.0, h / 3, u);
                     }

                     if (underline) {
                        this.drawLine(width / 2.0 + 1.0, h / 2, (width + currentFont.getStringWidth(words)) / 2.0 + 1.0, h / 2, u);
                     }

                     width += currentFont.getStringWidth(words);
                  }
               }
            }
         } else {
            this.font.drawString(text, 0.0, 0.0, c, shadow);
         }

         if (!wasBlend) {
            GL11.glDisable(3042);
         }

         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         return (int)(x + this.getStringWidth(text));
      }
   }

   private String toRandom(XFont font, String text) {
      String newText = "";
      String allowedCharacters = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000";

      for (char c : text.toCharArray()) {
         if (ChatAllowedCharacters.isAllowedCharacter(c)) {
            int index = this.fontRandom
               .nextInt(
                  "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .length()
               );
            newText = newText
               + "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                  .toCharArray()[index];
         }
      }

      return newText;
   }

   public int getStringHeight(String text) {
      return text == null ? 0 : this.font.getStringHeight(text) / 2;
   }

   public int getHeight() {
      return this.font.getHeight() / 2;
   }

   public static String getFormatFromString(String text) {
      String format = "";
      int marker = -1;

      while ((marker = text.indexOf('§', marker + 1)) != -1) {
         if (marker < text.length() - 1) {
            char code = text.charAt(marker + 1);
            if (isFormatColor(code)) {
               format = "§" + code;
            } else if (isFormatSpecial(code)) {
               format = format + "§" + code;
            }
         }
      }

      return format;
   }

   private static boolean isFormatSpecial(char formatChar) {
      return formatChar >= 'k' && formatChar <= 'o' || formatChar >= 'K' && formatChar <= 'O' || formatChar == 'r' || formatChar == 'R';
   }

   public int getColorCode(char formatCode) {
      return this.colorCode["0123456789abcdef".indexOf(formatCode)];
   }

   public void setBidiFlag(boolean state) {
      this.bidi = state;
   }

   public boolean getBidiFlag() {
      return this.bidi;
   }

   private int sizeStringToWidth(String str, int wrapWidth) {
      int var3 = str.length();
      int var4 = 0;
      int var5 = 0;
      int var6 = -1;

      for (boolean var7 = false; var5 < var3; var5++) {
         char var8 = str.charAt(var5);
         switch (var8) {
            case '\n':
               var5--;
               break;
            case ' ':
               var6 = var5;
            default:
               var4 += this.getStringWidth(Character.toString(var8));
               if (var7) {
                  var4++;
               }
               break;
            case '§':
               if (var5 < var3 - 1) {
                  char var9 = str.charAt(++var5);
                  if (var9 == 'l' || var9 == 'L') {
                     var7 = true;
                  } else if (var9 == 'r' || var9 == 'R' || isFormatColor(var9)) {
                     var7 = false;
                  }
               }
         }

         if (var8 == '\n') {
            var6 = ++var5;
            break;
         }

         if (var4 > wrapWidth) {
            break;
         }
      }

      return var5 != var3 && var6 != -1 && var6 < var5 ? var6 : var5;
   }

   private static boolean isFormatColor(char colorChar) {
      return colorChar >= '0' && colorChar <= '9' || colorChar >= 'a' && colorChar <= 'f' || colorChar >= 'A' && colorChar <= 'F';
   }

   public int getCharWidth(char c) {
      return this.getStringWidth(Character.toString(c));
   }

   public int getStringWidth(String text) {
      if (text == null) {
         return 0;
      } else if (!text.contains("§")) {
         return this.font.getStringWidth(text) / 2;
      } else {
         String[] parts = text.split("§");
         XFont currentFont = this.font;
         int width = 0;
         boolean bold = false;
         boolean italic = false;

         for (int index = 0; index < parts.length; index++) {
            if (parts[index].length() > 0) {
               if (index == 0) {
                  width += currentFont.getStringWidth(parts[index]);
               } else {
                  String words = parts[index].substring(1);
                  char type = parts[index].charAt(0);
                  int colorIndex = this.colorcodeIdentifiers.indexOf(type);
                  if (colorIndex != -1) {
                     if (colorIndex < 16) {
                        bold = false;
                        italic = false;
                     } else if (colorIndex != 16) {
                        if (colorIndex == 17) {
                           bold = true;
                        } else if (colorIndex != 18 && colorIndex != 19) {
                           if (colorIndex == 20) {
                              italic = true;
                           } else if (colorIndex == 21) {
                              bold = false;
                              italic = false;
                           }
                        }
                     }
                  }

                  if (bold && italic) {
                     currentFont = this.boldItalicFont;
                  } else if (bold) {
                     currentFont = this.boldFont;
                  } else if (italic) {
                     currentFont = this.italicFont;
                  } else {
                     currentFont = this.font;
                  }

                  width += currentFont.getStringWidth(words);
               }
            }
         }

         return width / 2;
      }
   }

   public void setFont(Font font, boolean antiAlias, int charOffset) {
      synchronized (this) {
         this.font = new XFont(font, antiAlias, charOffset);
         this.boldFont = new XFont(font.deriveFont(1), antiAlias, charOffset);
         this.italicFont = new XFont(font.deriveFont(2), antiAlias, charOffset);
         this.boldItalicFont = new XFont(font.deriveFont(3), antiAlias, charOffset);
         this.FONT_HEIGHT = this.getHeight();
      }
   }

   public XFont getFont() {
      return this.font;
   }

   public String getFontName() {
      return this.font.getFont().getFontName();
   }

   public int getSize() {
      return this.font.getFont().getSize();
   }

   public List<String> wrapWords(String text, double width) {
      List<String> finalWords = new ArrayList<>();
      if (this.getStringWidth(text) > width) {
         String[] words = text.split(" ");
         String currentWord = "";
         char lastColorCode = '\uffff';

         for (String word : words) {
            for (int i = 0; i < word.toCharArray().length; i++) {
               char c = word.toCharArray()[i];
               if (c == 167 && i < word.toCharArray().length - 1) {
                  lastColorCode = word.toCharArray()[i + 1];
               }
            }

            if (this.getStringWidth(currentWord + word + " ") < width) {
               currentWord = currentWord + word + " ";
            } else {
               finalWords.add(currentWord);
               currentWord = lastColorCode == -1 ? word + " " : "§" + lastColorCode + word + " ";
            }
         }

         if (!currentWord.equals("")) {
            if (this.getStringWidth(currentWord) < width) {
               finalWords.add(lastColorCode == -1 ? currentWord + " " : "§" + lastColorCode + currentWord + " ");
               currentWord = "";
            } else {
               for (String s : this.formatString(currentWord, width)) {
                  finalWords.add(s);
               }
            }
         }
      } else {
         finalWords.add(text);
      }

      return finalWords;
   }

   public List<String> formatString(String s, double width) {
      List<String> finalWords = new ArrayList<>();
      String currentWord = "";
      char lastColorCode = '\uffff';

      for (int i = 0; i < s.toCharArray().length; i++) {
         char c = s.toCharArray()[i];
         if (c == 167 && i < s.toCharArray().length - 1) {
            lastColorCode = s.toCharArray()[i + 1];
         }

         if (this.getStringWidth(currentWord + c) < width) {
            currentWord = currentWord + c;
         } else {
            finalWords.add(currentWord);
            currentWord = lastColorCode == -1 ? String.valueOf(c) : "§" + lastColorCode + c;
         }
      }

      if (!currentWord.equals("")) {
         finalWords.add(currentWord);
      }

      return finalWords;
   }

   private void drawLine(double x, double y, double x1, double y1, float width) {
      GL11.glDisable(3553);
      GL11.glLineWidth(width);
      GL11.glBegin(1);
      GL11.glVertex2d(x, y);
      GL11.glVertex2d(x1, y1);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   public boolean isAntiAliasing() {
      return this.font.isAntiAlias() && this.boldFont.isAntiAlias() && this.italicFont.isAntiAlias() && this.boldItalicFont.isAntiAlias();
   }

   public void setAntiAliasing(boolean antiAlias) {
      this.font.setAntiAlias(antiAlias);
      this.boldFont.setAntiAlias(antiAlias);
      this.italicFont.setAntiAlias(antiAlias);
      this.boldItalicFont.setAntiAlias(antiAlias);
   }

   private void setupMinecraftColorcodes() {
      for (int index = 0; index < 32; index++) {
         int var6 = (index >> 3 & 1) * 85;
         int var7 = (index >> 2 & 1) * 170 + var6;
         int var8 = (index >> 1 & 1) * 170 + var6;
         int var9 = (index >> 0 & 1) * 170 + var6;
         if (index == 6) {
            var7 += 85;
         }

         if (index >= 16) {
            var7 /= 4;
            var8 /= 4;
            var9 /= 4;
         }

         this.colorCode[index] = (var7 & 0xFF) << 16 | (var8 & 0xFF) << 8 | var9 & 0xFF;
      }
   }

   public String trimStringToWidth(String text, int maxWidth) {
      return this.trimStringToWidth(text, maxWidth, false);
   }

   public String trimStringToWidth(String text, int maxWidth, boolean reverse) {
      StringBuilder trimmed = new StringBuilder();
      int width = 0;
      int start = reverse ? text.length() - 1 : 0;
      int step = reverse ? -1 : 1;
      boolean expectingFormat = false;
      boolean bold = false;

      for (int index = start; index >= 0 && index < text.length() && width < maxWidth; index += step) {
         char character = text.charAt(index);
         int characterWidth = this.getStringWidth(Character.toString(character));
         if (expectingFormat) {
            expectingFormat = false;
            if (character == 'l' || character == 'L') {
               bold = true;
            } else if (character == 'r' || character == 'R') {
               bold = false;
            }
         } else if (characterWidth < 0) {
            expectingFormat = true;
         } else {
            width += characterWidth;
            if (bold) {
               width++;
            }
         }

         if (width > maxWidth) {
            break;
         }

         if (reverse) {
            trimmed.insert(0, character);
         } else {
            trimmed.append(character);
         }
      }

      return trimmed.toString();
   }

   public List<String> listFormattedStringToWidth(String str, int wrapWidth) {
      return Arrays.asList(this.wrapFormattedStringToWidth(str, wrapWidth).split("\n"));
   }

   protected String wrapFormattedStringToWidth(String str, int wrapWidth) {
      int var3 = this.sizeStringToWidth(str, wrapWidth);
      if (str.length() <= var3) {
         return str;
      } else {
         String var4 = str.substring(0, var3);
         char var5 = str.charAt(var3);
         boolean var6 = var5 == ' ' || var5 == '\n';
         String var7 = getFormatFromString(var4) + str.substring(var3 + (var6 ? 1 : 0));
         return var4 + "\n" + this.wrapFormattedStringToWidth(var7, wrapWidth);
      }
   }

   public Color getColor(int colorCode, float alpha) {
      return new Color((colorCode >> 16) / 255.0F, (colorCode >> 8 & 0xFF) / 255.0F, (colorCode & 0xFF) / 255.0F, alpha);
   }

   private String setupColorcodeIdentifier() {
      String minecraftColorCodes = "0123456789abcdefklmnor";

      for (int i = 0; i < this.customColorCodes.length; i++) {
         if (this.customColorCodes[i] != null) {
            minecraftColorCodes = minecraftColorCodes + (char)i;
         }
      }

      return minecraftColorCodes;
   }

   public void onResourceManagerReload(IResourceManager resourceManager) {
   }
}
