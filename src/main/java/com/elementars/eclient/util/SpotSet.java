package com.elementars.eclient.util;

import com.elementars.eclient.module.render.LogoutSpots;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public class SpotSet extends HashSet<LogoutSpots.LogoutPos> {
   public Pair<Boolean, LogoutSpots.LogoutPos> removeIfReturn(Predicate<? super LogoutSpots.LogoutPos> filter) {
      Set<LogoutSpots.LogoutPos> oldlist = new HashSet<>(this);
      boolean removed = this.removeIf(filter);
      if (!removed) {
         return new Pair<>(false, null);
      } else {
         LogoutSpots.LogoutPos logoutPos = null;

         for (LogoutSpots.LogoutPos pos : oldlist) {
            if (!this.contains(pos)) {
               logoutPos = pos;
               break;
            }
         }

         return new Pair<>(true, logoutPos);
      }
   }
}
