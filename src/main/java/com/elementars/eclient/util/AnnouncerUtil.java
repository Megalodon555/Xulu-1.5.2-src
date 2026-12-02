package com.elementars.eclient.util;

import com.elementars.eclient.module.misc.Announcer;

public class AnnouncerUtil {
   public static String getBlockBreak(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just broke a " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתרבש עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getMove(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just moved " + s + " feet thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב טיפ <> יתזז עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getCraft(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just crafted " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתרצי עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getPickedUp(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just picked up a " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתמרה עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getSmelted(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just smelted " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתכתה עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getRespawn() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just respawned thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב הייחתל יתמק עגרכ" : "null";
      }
   }

   public static String getPlaced(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just placed a " + s + " block thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתחנה עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getDropped(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just dropped a " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתלפה עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getChat() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just opened chat thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב ט'צה תא יתחתפ עגרכ" : "null";
      }
   }

   public static String getPickBlock() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just used pick block thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב קולב קיפב יתשמתשה עגרכ" : "null";
      }
   }

   public static String getConsole() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just opened my console thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב לוסנוקת יתחתפ עגרכ" : "null";
      }
   }

   public static String getFullScreen() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just turned full screen mode thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב ןירקס לופ יתישע עגרכ" : "null";
      }
   }

   public static String getPause() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just paused my game thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב קחשמל זואפ יתישע עגרכ" : "null";
      }
   }

   public static String getInventory() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just opened my inventory thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב ילש ירוטנבניאה תא יתחתפ עגרכ" : "null";
      }
   }

   public static String getPlayerList() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just looked at the player list thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב םינקחשה תמישר לע יתלכתסה עגרכ" : "null";
      }
   }

   public static String getScreenShot() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just took a screen shot thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב ךסמ םוליצ יתישע עגרכ" : "null";
      }
   }

   public static String getSwappedHands() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just swapped hands thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב םיידי יתפלחה עגרכ" : "null";
      }
   }

   public static String getCrouched() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just crouched thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב יתפפוכתה עגרכ" : "null";
      }
   }

   public static String getPerspectives() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just changed perspectives thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב טבמ תדוקנ יתפלחה עגרכ" : "null";
      }
   }

   public static String getJumped() {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just jumped thanks to Xulu!";
      } else {
         return Announcer.mode.getValue().equalsIgnoreCase("Hebrew") ? "!Xulu תוכזב יתצפק עגרכ" : "null";
      }
   }

   public static String getAte(String s) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just ate a " + s + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב <> יתלכא עגרכ";
         return x.replaceAll("<>", s);
      } else {
         return "null";
      }
   }

   public static String getAttacked(String s, String s2) {
      if (Announcer.mode.getValue().equalsIgnoreCase("English")) {
         return "I just attacked " + s + " with a " + s2 + " thanks to Xulu!";
      } else if (Announcer.mode.getValue().equalsIgnoreCase("Hebrew")) {
         String x = "!Xulu תוכזב :: םע <> תא יתפקת עגרכ";
         x = x.replaceAll("<>", s);
         return x.replaceAll("::", s2);
      } else {
         return "null";
      }
   }
}
