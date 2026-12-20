package nexus.io.tio.chat.common.facade;

import nexus.io.tio.cloud.rpc.RpcInvoker;

public class FacadeInvoker extends RpcInvoker {
  public FacadeInvoker(Class<?> facadeType, Object target) {
    super(facadeType, target);
  }
}
