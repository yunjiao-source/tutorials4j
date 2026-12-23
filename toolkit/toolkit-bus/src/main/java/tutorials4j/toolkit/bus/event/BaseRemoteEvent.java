package tutorials4j.toolkit.bus.event;

import lombok.Getter;
import lombok.Setter;
import org.springframework.cloud.bus.event.Destination;
import org.springframework.cloud.bus.event.RemoteApplicationEvent;
import org.springframework.core.style.ToStringCreator;

/**
 * 远程总线事件基类，在 Spring Cloud Bus 广播的事件中携带发布者与业务数据。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class BaseRemoteEvent extends RemoteApplicationEvent {
  private String data;
  private String publisher;

  /** 创建一个无参事件实例，供框架反序列化使用。 */
  public BaseRemoteEvent() {}

  /**
   * 创建远程总线事件。
   *
   * @param source 事件源
   * @param originService 来源服务标识
   * @param destination 目标服务
   */
  public BaseRemoteEvent(Object source, String originService, Destination destination) {
    super(source, originService, destination);
  }

  /**
   * 返回包含事件标识、来源服务、目标服务、发布者与数据的字符串表示。
   *
   * @return 事件字符串表示
   */
  @Override
  public String toString() {
    return new ToStringCreator(this)
        .append("id", getId())
        .append("originService", getOriginService())
        .append("destinationService", getDestinationService())
        .append("publisher", getPublisher())
        .append("data", getData())
        .toString();
  }
}
