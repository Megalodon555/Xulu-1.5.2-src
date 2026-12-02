package com.elementars.eclient.util;

public class Triplet<T, S, U> {
   T first;
   S second;
   U third;

   public Triplet(T first, S second, U third) {
      this.first = first;
      this.second = second;
      this.third = third;
   }

   public T getFirst() {
      return this.first;
   }

   public S getSecond() {
      return this.second;
   }

   public U getThird() {
      return this.third;
   }

   public void setFirst(T first) {
      this.first = first;
   }

   public void setSecond(S second) {
      this.second = second;
   }

   public void setThird(U third) {
      this.third = third;
   }
}
