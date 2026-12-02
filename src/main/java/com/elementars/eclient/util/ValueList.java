package com.elementars.eclient.util;

import com.elementars.eclient.config.Bind;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;

public class ValueList extends ArrayList<Value<?>> {
   @Override
   public boolean isEmpty() {
      if (super.isEmpty()) {
         return true;
      } else {
         boolean test = true;

         for (Value<?> value : this) {
            if (!(value.getValue() instanceof Bind)) {
               test = false;
               break;
            }
         }

         return test;
      }
   }
}
