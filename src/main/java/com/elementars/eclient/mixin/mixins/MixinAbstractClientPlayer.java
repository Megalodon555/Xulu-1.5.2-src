package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.cape.Capes;
import com.elementars.eclient.module.render.Cape;
import javax.annotation.Nullable;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractClientPlayer.class})
public abstract class MixinAbstractClientPlayer {
   @Shadow
   @Nullable
   protected abstract NetworkPlayerInfo getPlayerInfo();

   @Inject(
      method = {"getLocationCape"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void getLocationCape(CallbackInfoReturnable<ResourceLocation> callbackInfoReturnable) {
      if (Cape.isEnabled()) {
         NetworkPlayerInfo info = this.getPlayerInfo();
         if (info != null && Capes.isCapeUser(info.getGameProfile().getName())) {
            callbackInfoReturnable.setReturnValue(new ResourceLocation("textures/eclient/cape.png"));
         }
      }
   }
}
