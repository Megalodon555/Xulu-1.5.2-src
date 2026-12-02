package com.elementars.eclient.config;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Module;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Value<T> {
   private String name;
   private Module parent;
   private Value.Mode mode;
   private T value;
   private ArrayList<T> options;
   private T min;
   private T max;
   private Consumer<OnChangedValue<T>> changeTask = null;
   private Predicate<T> visibleCheck = null;
   private Predicate<T> filter = null;
   private String filterError = null;

   public Value(String name, Module parent, T value, ArrayList<T> options) {
      this.name = name;
      this.parent = parent;
      this.value = value;
      this.options = options;
      this.mode = Value.Mode.MODE;
   }

   public Value(String name, Module parent, T value, T[] options) {
      this.name = name;
      this.parent = parent;
      this.value = value;
      this.options = new ArrayList<>(Arrays.asList(options));
      this.mode = Value.Mode.MODE;
      if (value instanceof Enum) {
         this.mode = Value.Mode.ENUM;
      }
   }

   public Value(String name, Module parent, T value) {
      this.name = name;
      this.parent = parent;
      this.value = value;
      this.mode = Value.Mode.UNKNOWN;
      if (value instanceof Boolean) {
         this.mode = Value.Mode.TOGGLE;
      } else if (value instanceof Bind) {
         this.mode = Value.Mode.BIND;
      } else if (value instanceof TextBox) {
         this.mode = Value.Mode.TEXT;
      }
   }

   public Value(String name, Module parent, T value, T min, T max) {
      this.name = name;
      this.parent = parent;
      this.value = value;
      this.min = min;
      this.max = max;
      this.mode = Value.Mode.NUMBER;
   }

   public String getName() {
      return this.name;
   }

   public Module getParentMod() {
      return this.parent;
   }

   public ArrayList<T> getOptions() {
      return this.options;
   }

   public String getCorrectString(String stringIn) {
      if (this.value instanceof String) {
          for (T option : this.options) {
             String s = (String)option;
            if (s.equalsIgnoreCase(stringIn)) {
               return s;
            }
         }

         return null;
      } else if (this.mode == Value.Mode.ENUM) {
         for (T sx : this.options) {
            if (sx.toString().equalsIgnoreCase(stringIn)) {
               return Xulu.getTitle(sx.toString());
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public T getCorrectOption(String stringIn) {
      if (this.mode == Value.Mode.ENUM) {
         for (T s : this.options) {
            if (s.toString().equalsIgnoreCase(stringIn)) {
               return s;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void setEnumValue(String value) {
      for (Enum e : (Enum[])((Enum)this.value).getClass().getEnumConstants()) {
         if (e.name().equalsIgnoreCase(value)) {
            T old = this.value;
            this.value = (T)e;
            if (this.changeTask != null) {
               this.changeTask.accept(new OnChangedValue<>(old, (T)e));
            }
         }
      }
   }

   public T getMax() {
      return this.max;
   }

   public T getMin() {
      return this.min;
   }

   public T getValue() {
      return this.value;
   }

   public void setValue(T value) {
      if (this.value != value) {
         if (this.filter != null && !this.filter.test(value)) {
            if (this.filterError != null) {
               Command.sendChatMessage("&c" + this.filterError);
            }

            return;
         }

         T old = this.value;
         this.value = value;
         if (this.changeTask != null) {
            this.changeTask.accept(new OnChangedValue<>(old, value));
         }
      }
   }

   public boolean isMode() {
      return this.mode == Value.Mode.MODE;
   }

   public boolean isToggle() {
      return this.mode == Value.Mode.TOGGLE;
   }

   public boolean isNumber() {
      return this.mode == Value.Mode.NUMBER;
   }

   public boolean isEnum() {
      return this.mode == Value.Mode.ENUM;
   }

   public boolean isBind() {
      return this.mode == Value.Mode.BIND;
   }

   public boolean isText() {
      return this.mode == Value.Mode.TEXT;
   }

   public Value<T> onChanged(Consumer<OnChangedValue<T>> run) {
      this.changeTask = run;
      return this;
   }

   public Value<T> visibleWhen(Predicate<T> predicate) {
      this.visibleCheck = predicate;
      return this;
   }

   public Value<T> newValueFilter(Predicate<T> predicate) {
      this.filter = predicate;
      return this;
   }

   public Value<T> withFilterError(String s) {
      this.filterError = s;
      return this;
   }

   public boolean isVisible() {
      return this.visibleCheck == null ? true : this.visibleCheck.test(this.value);
   }

   static enum Mode {
      UNKNOWN,
      MODE,
      ENUM,
      TOGGLE,
      NUMBER,
      BIND,
      TEXT;
   }
}
