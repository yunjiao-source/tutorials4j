package tutorials4j.toolkit.bus.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.bus.jackson.RemoteApplicationEventScan;

/**
 * Spring Cloud Bus 工具包自动装配，扫描 {@code spring.cloud.bus.base-packages} 下的远程事件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@RemoteApplicationEventScan(basePackages = "${spring.cloud.bus.base-packages}")
public class BusToolkitAutoConfiguration {
  /** 输出总线工具包自动装配的跟踪日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-BUS] Bus Toolkit Auto Configuration");
  }
}
