package tutorials4j.feature.upms.component;

import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tutorials4j.feature.core.properties.UpmsFeatureProperties;
import tutorials4j.feature.upms.service.AuthHistoryService;

/**
 * XXL-JOB 定时任务组件，提供清理过期认证历史数据等定时任务。
 *
 * @author Yun Jiao
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class XxlJobComponent {
  private final UpmsFeatureProperties properties;
  private final AuthHistoryService authHistoryService;

  /** 清理过期的认证历史数据，每次清理配置的最大条数，并循环执行直至没有数据可删或达到最大循环次数。 */
  @XxlJob("clearAuthHistoryExpiredData")
  public void clearAuthHistoryExpiredData() {
    if (log.isDebugEnabled()) {
      log.debug("执行XxlJob任务：{}", properties.getClearAuthHistory());
    }
    int loopCount = properties.getClearAuthHistory().getMaxLoopCount();
    for (int i = 0; i <= loopCount; i++) {
      int rows = authHistoryService.clearExpireData();
      if (rows <= 0) {
        break;
      }
    }
  }
}
