package tutorials4j.toolkit.core.concurrent;

import java.util.concurrent.ThreadFactory;
import lombok.RequiredArgsConstructor;

/**
 * 简单命名线程工厂。
 *
 * <p>使用统一的线程名称前缀创建线程，并设置线程是否为守护线程。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class SimpleNamedThreadFactory implements ThreadFactory {
  private final String threadNamePrefix;
  private final boolean daemon;

  /**
   * 创建线程并设置名称与守护线程标记。
   *
   * @param r 线程执行的任务
   * @return 新创建的线程
   */
  @Override
  public Thread newThread(Runnable r) {
    String uniquePrefix = threadNamePrefix + "-";
    Thread t = new Thread(r, uniquePrefix);
    t.setDaemon(daemon);
    return t;
  }
}
