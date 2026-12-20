package nexus.io.tio.chat.common.facade;

import nexus.io.tio.chat.common.consts.ChatCode;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.cloud.client.ServiceClient;
import nexus.io.tio.cloud.rpc.RpcClient;
import nexus.io.tio.utils.environment.EnvUtils;

/** 内部调用使用 Chat 密钥，并保留对方返回的业务码和提示。 */
public class FacadeClient {
  public static final String SECRET_HEADER = "x-internal-secret";

  public static <T> T create(Class<T> facadeType, String serviceId, String path) {
    return new RpcClient(ServiceClient.me(), request -> request.header(SECRET_HEADER, secret()),
        (code, msg) -> ChatErrors.of(code == null ? ChatCode.SERVER_ERROR : code, msg))
            .create(facadeType, serviceId, path);
  }

  public static String secret() {
    return EnvUtils.get("chat.internal.secret", "tio-chat-internal");
  }
}
