package com.elementars.eclient.util;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nonnull;

public class ListHelper {
   public static String longest(@Nonnull List<String> list) {
      Objects.requireNonNull(list);
      if (list.isEmpty()) {
         return null;
      } else {
         String s = list.get(0);

         for (String st : list) {
            if (st.length() > s.length()) {
               s = st;
            }
         }

         return s;
      }
   }

   public static String longest(@Nonnull String[] list) {
      Objects.requireNonNull(list);
      List<String> list1 = Arrays.asList(list);
      if (list1.isEmpty()) {
         return null;
      } else {
         String s = list1.get(0);

         for (String st : list) {
            if (st.length() > s.length()) {
               s = st;
            }
         }

         return s;
      }
   }
}
