package com.elementars.eclient.module.core;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.GLSLShaders;
import com.elementars.eclient.config.Value;

public class TitleScreenShader extends Module {
   public final Value<String> mode = this.register(new Value<>("Mode", this, "Random", new String[]{"Random", "Select"}));
   public final Value<GLSLShaders> shader = this.register(new Value<>("Shader", this, GLSLShaders.ICYFIRE, GLSLShaders.values()));
   public static Value<Integer> fps;

   public TitleScreenShader() {
      super("TitleScreenShader", "Displays cool graphics for the main menu background", 0, Category.CORE, false);
      fps = this.register(new Value<>("FPS", this, 60, 5, 60));
   }
}
