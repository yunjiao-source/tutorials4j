package tutorials4j.feature.bus.event.remote;

import tutorials4j.feature.core.event.local.AuthEvent;
import tutorials4j.toolkit.bus.event.BaseRemoteEvent;
import tutorials4j.toolkit.core.util.SecurityUtils;
import tutorials4j.toolkit.json.util.JacksonUtils;

/**
 * 认证远程事件，将本地认证事件序列化后通过事件总线发送到其他服务。
 *
 * @author YunJiao Yang
 */
public class AuthRemoteEvent extends BaseRemoteEvent {

  /** 创建空的认证远程事件。 */
  public AuthRemoteEvent() {
    super();
  }

  /**
   * 创建认证远程事件。
   *
   * @param source 事件源
   * @param originService 来源服务标识
   * @param event 本地认证事件
   */
  public AuthRemoteEvent(Object source, String originService, AuthEvent event) {
    super(new Object(), originService, DEFAULT_DESTINATION_FACTORY.getDestination(null));
    setData(JacksonUtils.instance.toJson(event));
    setPublisher(SecurityUtils.getAccount());
  }
}
