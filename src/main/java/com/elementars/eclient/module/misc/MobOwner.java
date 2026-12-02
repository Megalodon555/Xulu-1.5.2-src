package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AbstractHorse;

public class MobOwner extends Module {
   private List<AbstractHorse> mobs = new ArrayList<>();
   private Map<String, String> uuidToName = new HashMap<>();

   public MobOwner() {
      super("MobOwner", "Displays the owners of tamed mobs", 0, Category.MISC, true);
   }

   @Override
   public void onUpdate() {
      if (mc.world != null) {
         for (Entity e : mc.world.loadedEntityList) {
            if (e instanceof AbstractHorse) {
               AbstractHorse horse = (AbstractHorse)e;
               if (!this.mobs.contains(horse)) {
                  this.mobs.add(horse);
                  UUID uuid = horse.getOwnerUniqueId();
                  if (uuid == null) {
                     horse.setCustomNameTag("Not tamed");
                  } else {
                     String uuidString = uuid.toString().replace("-", "");
                     String name = "";
                     if (this.uuidToName.get(name) != null) {
                        name = this.uuidToName.get(name);
                     } else {
                        try {
                           String s = requestName(uuidString);
                           JsonElement element = new JsonParser().parse(s);
                           JsonArray array = element.getAsJsonArray();
                           if (array.size() == 0) {
                              Command.sendChatMessage("Couldn't find player name. (1)");
                              continue;
                           }

                           name = array.get(array.size() - 1).getAsJsonObject().get("name").getAsString();
                           this.uuidToName.put(uuidString, name);
                        } catch (Exception var10) {
                           var10.printStackTrace();
                           Command.sendChatMessage("Couldn't find player name. (2)");
                           continue;
                        }
                     }

                     horse.setCustomNameTag("Owner: " + name);
                  }
               }
            }
         }
      }
   }

   private static String requestName(String uuid) {
      try {
         String query = "https://api.mojang.com/user/profiles/" + uuid + "/names";
         URL url = new URL(query);
         HttpURLConnection conn = (HttpURLConnection)url.openConnection();
         conn.setConnectTimeout(5000);
         conn.setRequestMethod("GET");
         InputStream in = new BufferedInputStream(conn.getInputStream());
         String res = convertStreamToString(in);
         in.close();
         conn.disconnect();
         return res;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   private static String convertStreamToString(InputStream is) {
      Scanner s = new Scanner(is).useDelimiter("\\A");
      return s.hasNext() ? s.next() : "/";
   }
}
