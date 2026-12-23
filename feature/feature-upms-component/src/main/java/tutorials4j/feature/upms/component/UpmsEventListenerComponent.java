package tutorials4j.feature.upms.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.bus.BusProperties;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import tutorials4j.feature.bus.event.remote.AuthRemoteEvent;
import tutorials4j.feature.core.event.local.AuthEvent;
import tutorials4j.feature.upms.service.AuthHistoryService;
import tutorials4j.toolkit.core.util.SpringUtils;

/**
 * UPMS 事件监听组件，监听本地认证事件并记录认证历史，同时发布认证远程事件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UpmsEventListenerComponent {
  private final BusProperties busProperties;
  private final AuthHistoryService authHistoryService;

  /**
   * 异步处理本地认证事件：保存认证历史记录，并发布认证远程事件以通知其他服务。
   *
   * @param authEvent 本地认证事件
   */
  @Async
  @EventListener
  public void loginEventHandler(AuthEvent authEvent) {
    if (log.isDebugEnabled()) {
      log.debug("发布事件：{}", authEvent);
    }

    authHistoryService.createByAuthEvent(authEvent);

    AuthRemoteEvent are = new AuthRemoteEvent(this, busProperties.getId(), authEvent);
    SpringUtils.getApplicationContext().publishEvent(are);
  }
}
