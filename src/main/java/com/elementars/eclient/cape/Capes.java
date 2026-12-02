package com.elementars.eclient.cape;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;

public class Capes {
   public static ArrayList<String> lines = new ArrayList<>();

   public static void getUsersCape() {
      try {
         URL url = new URL("https://www.pastebin.com/raw/MiWJDQRF");
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(url.openStream()));

         String line;
         while ((line = bufferedReader.readLine()) != null) {
            lines.add(line);
         }

         bufferedReader.close();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static boolean isCapeUser(String name) {
      return lines.contains(name);
   }
}
