package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.OutlineESP;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Render.class})
public abstract class MixinRenderer<T extends Entity> {
   @Shadow
   protected abstract boolean bindEntityTexture(T var1);

   @Redirect(
      method = {"doRender"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/entity/Render;renderOutlines:Z"
      )
   )
   public boolean doRender(Render render) {
      return Xulu.MODULE_MANAGER.getModuleByName("OutlineESP").isToggled() && OutlineESP.krOE;
   }
}
