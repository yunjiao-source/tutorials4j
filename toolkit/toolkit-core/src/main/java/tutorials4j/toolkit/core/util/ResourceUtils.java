package tutorials4j.toolkit.core.util;

import cn.hutool.core.codec.Base64;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Strings;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.FileCopyUtils;

/**
 * 资源访问工具类。
 *
 * <p>基于 Spring {@link PathMatchingResourcePatternResolver} 以单例方式提供资源加载， 支持获取资源、文件、 输入流、URI、URL
 * 以及资源元信息与字节内容。
 *
 * @author YunJiao Yang
 */
@Slf4j
public class ResourceUtils {

  private final PathMatchingResourcePatternResolver pathMatchingResourcePatternResolver;

  /** 私有构造，初始化资源模式解析器。 */
  private ResourceUtils() {
    this.pathMatchingResourcePatternResolver = new PathMatchingResourcePatternResolver();
  }

  /** 静态内部类，持有 ResourceUtils 单例。 */
  private static class Holder {
    private static final ResourceUtils INSTANCE = new ResourceUtils();
  }

  /**
   * 获取 ResourceUtils 单例。
   *
   * @return 工具类单例
   */
  public static ResourceUtils getInstance() {
    return ResourceUtils.Holder.INSTANCE;
  }

  /**
   * 加载指定位置的资源。
   *
   * @param location 资源位置
   * @return 资源对象
   */
  public Resource getResource(String location) {
    return pathMatchingResourcePatternResolver.getResource(location);
  }

  /**
   * 获取资源对应的文件。
   *
   * @param location 资源位置
   * @return 资源对应的文件
   * @throws IOException 无法解析为文件时抛出
   */
  public File getFile(String location) throws IOException {
    return getResource(location).getFile();
  }

  /**
   * 获取资源的输入流。
   *
   * @param location 资源位置
   * @return 资源输入流
   * @throws IOException 打开输入流失败时抛出
   */
  public InputStream getInputStream(String location) throws IOException {
    return getResource(location).getInputStream();
  }

  /**
   * 获取资源文件名。
   *
   * @param location 资源位置
   * @return 资源文件名
   */
  public String getFilename(String location) {
    return getResource(location).getFilename();
  }

  /**
   * 获取资源 URI。
   *
   * @param location 资源位置
   * @return 资源 URI
   * @throws IOException 解析 URI 失败时抛出
   */
  public URI getURI(String location) throws IOException {
    return getResource(location).getURI();
  }

  /**
   * 获取资源 URL。
   *
   * @param location 资源位置
   * @return 资源 URL
   * @throws IOException 解析 URL 失败时抛出
   */
  public URL getURL(String location) throws IOException {
    return getResource(location).getURL();
  }

  /**
   * 获取资源内容长度。
   *
   * @param location 资源位置
   * @return 资源内容长度
   * @throws IOException 读取资源长度失败时抛出
   */
  public long contentLength(String location) throws IOException {
    return getResource(location).contentLength();
  }

  /**
   * 获取资源最后修改时间。
   *
   * @param location 资源位置
   * @return 最后修改时间戳
   * @throws IOException 读取修改时间失败时抛出
   */
  public long lastModified(String location) throws IOException {
    return getResource(location).lastModified();
  }

  /**
   * 判断资源是否存在。
   *
   * @param location 资源位置
   * @return 资源存在返回 true，否则返回 false
   */
  public boolean exists(String location) {
    return getResource(location).exists();
  }

  /**
   * 判断资源是否为文件。
   *
   * @param location 资源位置
   * @return 是文件返回 true，否则返回 false
   */
  public boolean isFile(String location) {
    return getResource(location).isFile();
  }

  /**
   * 判断资源是否可读。
   *
   * @param location 资源位置
   * @return 可读返回 true，否则返回 false
   */
  public boolean isReadable(String location) {
    return getResource(location).isReadable();
  }

  /**
   * 判断资源是否处于打开状态。
   *
   * @param location 资源位置
   * @return 已打开返回 true，否则返回 false
   */
  public boolean isOpen(String location) {
    return getResource(location).isOpen();
  }

  /**
   * 按模式加载多个资源。
   *
   * @param locationPattern 资源位置模式
   * @return 匹配的资源数组
   * @throws IOException 加载资源失败时抛出
   */
  public Resource[] getResources(String locationPattern) throws IOException {
    return pathMatchingResourcePatternResolver.getResources(locationPattern);
  }

  /**
   * 判断资源位置是否为 URL。
   *
   * @param location 资源位置
   * @return 是 URL 返回 true，否则返回 false
   */
  public boolean isUrl(String location) {
    return org.springframework.util.ResourceUtils.isUrl(location);
  }

  /**
   * 判断资源位置是否为 classpath 资源。
   *
   * @param location 资源位置
   * @return 是 classpath 资源返回 true，否则返回 false
   */
  public boolean isClasspathUrl(String location) {
    return Strings.CS.startsWith(location, ResourceLoader.CLASSPATH_URL_PREFIX);
  }

  /**
   * 判断资源位置是否为 classpath* 资源。
   *
   * @param location 资源位置
   * @return 是 classpath* 资源返回 true，否则返回 false
   */
  public boolean isClasspathAllUrl(String location) {
    return Strings.CS.startsWith(location, ResourcePatternResolver.CLASSPATH_ALL_URL_PREFIX);
  }

  /**
   * 判断 URL 是否为 jar URL。
   *
   * @param url 待判断的 URL
   * @return 是 jar URL 返回 true，否则返回 false
   */
  public boolean isJarUrl(URL url) {
    return org.springframework.util.ResourceUtils.isJarURL(url);
  }

  /**
   * 判断 URL 是否为文件 URL。
   *
   * @param url 待判断的 URL
   * @return 是文件 URL 返回 true，否则返回 false
   */
  public boolean isFileUrl(URL url) {
    return org.springframework.util.ResourceUtils.isFileURL(url);
  }

  /**
   * 将资源内容读取为字节数组。
   *
   * <p>读取失败时记录错误日志并返回 null。
   *
   * @param resource 资源
   * @return 字节数组，读取失败时为 null
   */
  public byte[] toBytes(Resource resource) {
    try {
      InputStream inputStream = resource.getInputStream();
      return FileCopyUtils.copyToByteArray(inputStream);
    } catch (IOException e) {
      log.error("转换成字节数组失败", e);
      return null;
    }
  }

  /**
   * 将资源内容转换为 Base64 字符串。
   *
   * @param resource 资源
   * @return Base64 字符串
   */
  public String toBase64(Resource resource) {
    byte[] bytes = toBytes(resource);
    return Base64.encode(bytes);
  }
}
