package nexus.io.tio.chat.common.handler;

import nexus.io.tio.chat.common.consts.ChatCode;
import nexus.io.tio.chat.common.facade.FacadeClient;
import nexus.io.tio.chat.common.facade.FacadeInvoker;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.cloud.rpc.RpcHandler;

/** POST /internal/facade/{base|im}：服务间调用入口，只接受带内部密钥的请求，网关不转发 */
public class InternalFacadeHandler extends RpcHandler {

  public InternalFacadeHandler(Class<?> facadeType, Object target) {
    super(new FacadeInvoker(facadeType, target),
        request -> FacadeClient.secret().equals(request.getHeader(FacadeClient.SECRET_HEADER)),
        () -> ChatResp.fail(ChatCode.UNAUTHORIZED, "forbidden"), ChatResp::ok);
  }
}
