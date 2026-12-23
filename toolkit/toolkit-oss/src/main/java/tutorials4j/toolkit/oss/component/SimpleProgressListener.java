package tutorials4j.toolkit.oss.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.ProgressListener;

/**
 * 简单的上传/下载进度监听器工厂，将进度信息输出到日志。
 *
 * @author Yun Jiao
 */
@Slf4j
public class SimpleProgressListener {
  private static final String DOWNLOAD = "下载";
  private static final String UPLOAD = "上传";

  /**
   * 创建上传进度监听器。
   *
   * @return 上传进度监听器
   */
  public static ProgressListenerImpl uploadListener() {
    return new ProgressListenerImpl(UPLOAD);
  }

  /**
   * 创建下载进度监听器。
   *
   * @return 下载进度监听器
   */
  public static ProgressListenerImpl downloadListener() {
    return new ProgressListenerImpl(DOWNLOAD);
  }

  /** 进度监听器实现，按上传或下载场景输出开始、进度与结束日志。 */
  @RequiredArgsConstructor
  public static class ProgressListenerImpl implements ProgressListener {
    private final String prefix;

    /** 开始传输时输出日志。 */
    @Override
    public void start() {
      log.info(prefix + "进度开始");
    }

    /**
     * 传输过程中输出当前进度。
     *
     * @param progressSize 已传输大小
     * @param allSize 总大小，未知时为 {@code null}
     */
    @Override
    public void progress(long progressSize, Long allSize) {
      log.info("已" + prefix + " " + progressSize + " 总大小" + (allSize == null ? "未知" : allSize));
    }

    /** 传输结束时输出日志。 */
    @Override
    public void finish() {
      log.info(prefix + "结束");
    }
  }
}
