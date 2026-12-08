package nexus.io.tio.chat.all;

import nexus.io.tio.boot.module.GenericModule;
import nexus.io.tio.chat.ai.AiModule;
import nexus.io.tio.chat.base.BaseModule;
import nexus.io.tio.chat.generator.GeneratorModule;
import nexus.io.tio.chat.im.ImModule;
import nexus.io.tio.chat.oauth.OauthModule;
import nexus.io.tio.chat.system.SystemModule;
import nexus.io.tio.chat.ws.WsModule;

public final class ChatModules {
  private ChatModules() {
  }

  public static GenericModule[] all() {
    return new GenericModule[] {
        //
        new OauthModule(), new ImModule(), new BaseModule(), new SystemModule(), new AiModule(), new WsModule(),
        new GeneratorModule()
        //
    };
  }
}
