package com.elementars.eclient.event;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

public class EventManager {
   private Map<Class<? extends Event>, ArrayHelper<Data>> REGISTRY_MAP = new HashMap<>();

   public void register(Object o) {
      for (Method method : o.getClass().getDeclaredMethods()) {
         if (!this.isMethodBad(method)) {
            this.register(method, o);
         }
      }
   }

   public void register(Object o, Class<? extends Event> clazz) {
      for (Method method : o.getClass().getDeclaredMethods()) {
         if (!this.isMethodBad(method, clazz)) {
            this.register(method, o);
         }
      }
   }

   private void register(Method method, Object o) {
      Class<?> clazz = method.getParameterTypes()[0];
      final Data methodData = new Data(o, method, method.getAnnotation(EventTarget.class).value());
      if (!methodData.target.isAccessible()) {
         methodData.target.setAccessible(true);
      }

      if (this.REGISTRY_MAP.containsKey(clazz)) {
         if (!this.REGISTRY_MAP.get(clazz).contains(methodData)) {
            this.REGISTRY_MAP.get(clazz).add(methodData);
            this.sortListValue((Class<? extends Event>)clazz);
         }
      } else {
         this.REGISTRY_MAP.put((Class<? extends Event>)clazz, new ArrayHelper<Data>() {
            {
               this.add(methodData);
            }
         });
      }
   }

   public void unregister(Object o) {
      for (ArrayHelper<Data> flexibalArray : this.REGISTRY_MAP.values()) {
         for (Data methodData : flexibalArray) {
            if (methodData.source.equals(o)) {
               flexibalArray.remove(methodData);
            }
         }
      }

      this.cleanMap(true);
   }

   public void unregister(Object o, Class<? extends Event> clazz) {
      if (this.REGISTRY_MAP.containsKey(clazz)) {
         for (Data methodData : this.REGISTRY_MAP.get(clazz)) {
            if (methodData.source.equals(o)) {
               this.REGISTRY_MAP.get(clazz).remove(methodData);
            }
         }

         this.cleanMap(true);
      }
   }

   public void cleanMap(boolean b) {
      Iterator<Entry<Class<? extends Event>, ArrayHelper<Data>>> iterator = this.REGISTRY_MAP.entrySet().iterator();

      while (iterator.hasNext()) {
         if (!b || iterator.next().getValue().isEmpty()) {
            iterator.remove();
         }
      }
   }

   public void removeEnty(Class<? extends Event> clazz) {
      Iterator<Entry<Class<? extends Event>, ArrayHelper<Data>>> iterator = this.REGISTRY_MAP.entrySet().iterator();

      while (iterator.hasNext()) {
         if (iterator.next().getKey().equals(clazz)) {
            iterator.remove();
            break;
         }
      }
   }

   private void sortListValue(Class<? extends Event> clazz) {
      ArrayHelper<Data> flexibleArray = new ArrayHelper<>();

      for (byte b : Priority.VALUE_ARRAY) {
         for (Data methodData : this.REGISTRY_MAP.get(clazz)) {
            if (methodData.priority == b) {
               flexibleArray.add(methodData);
            }
         }
      }

      this.REGISTRY_MAP.put(clazz, flexibleArray);
   }

   private boolean isMethodBad(Method method) {
      return method.getParameterTypes().length != 1 || !method.isAnnotationPresent(EventTarget.class);
   }

   private boolean isMethodBad(Method method, Class<? extends Event> clazz) {
      return this.isMethodBad(method) || method.getParameterTypes()[0].equals(clazz);
   }

   public ArrayHelper<Data> get(Class<? extends Event> clazz) {
      return this.REGISTRY_MAP.get(clazz);
   }

   public void shutdown() {
      this.REGISTRY_MAP.clear();
   }
}
