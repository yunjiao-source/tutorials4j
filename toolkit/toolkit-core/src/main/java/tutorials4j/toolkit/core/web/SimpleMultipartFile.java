package tutorials4j.toolkit.core.web;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * 基于 Spring {@link Resource} 的简单 {@link MultipartFile} 实现。
 *
 * <p>将资源包装为上传文件，提供文件名、内容类型、大小与字节内容等信息。
 *
 * @author Yun Jiao
 */
public class SimpleMultipartFile implements MultipartFile {

  private final String name;
  private final String originalFilename;
  private final String contentType;
  private final Resource resource;
  private byte[] cachedBytes;

  /**
   * 构造简单上传文件。
   *
   * @param name 表单字段名
   * @param originalFilename 原始文件名
   * @param contentType 内容类型
   * @param resource 文件资源
   */
  public SimpleMultipartFile(
      String name, String originalFilename, String contentType, Resource resource) {
    this.name = name;
    this.originalFilename = originalFilename;
    this.contentType = contentType;
    this.resource = resource;
  }

  /**
   * 以资源文件名作为原始文件名构造简单上传文件。
   *
   * @param name 表单字段名
   * @param contentType 内容类型
   * @param resource 文件资源
   */
  public SimpleMultipartFile(String name, String contentType, Resource resource) {
    this(name, resource.getFilename(), contentType, resource);
  }

  /**
   * 获取表单字段名。
   *
   * @return 表单字段名
   */
  @Override
  public String getName() {
    return name;
  }

  /**
   * 获取原始文件名。
   *
   * @return 原始文件名
   */
  @Override
  public String getOriginalFilename() {
    return originalFilename;
  }

  /**
   * 获取内容类型。
   *
   * @return 内容类型
   */
  @Override
  public String getContentType() {
    return contentType;
  }

  /**
   * 判断文件内容是否为空。
   *
   * @return 内容为空返回 true，否则返回 false
   */
  @Override
  public boolean isEmpty() {
    return getSize() == 0;
  }

  /**
   * 获取文件内容大小。
   *
   * @return 文件大小（字节）
   * @throws UncheckedIOException 读取资源大小失败时抛出
   */
  @Override
  public long getSize() {
    if (cachedBytes != null) {
      return cachedBytes.length;
    }
    try {
      return resource.contentLength();
    } catch (IOException e) {
      throw new UncheckedIOException("读取资源大小失败: " + resource.getDescription(), e);
    }
  }

  /**
   * 获取文件内容字节数组，首次读取后会缓存结果。
   *
   * @return 文件内容字节数组
   * @throws IOException 读取资源内容失败时抛出
   */
  @Override
  public byte[] getBytes() throws IOException {
    if (cachedBytes == null) {
      cachedBytes = resource.getContentAsByteArray();
    }
    return cachedBytes;
  }

  /**
   * 获取文件内容输入流。
   *
   * @return 文件内容输入流
   * @throws IOException 读取资源内容失败时抛出
   */
  @Override
  public InputStream getInputStream() throws IOException {
    return new ByteArrayInputStream(getBytes());
  }

  /**
   * 将文件内容写入目标文件。
   *
   * @param dest 目标文件
   * @throws IOException 写入文件失败时抛出
   */
  @Override
  public void transferTo(File dest) throws IOException {
    Files.write(dest.toPath(), getBytes());
  }

  /**
   * 获取底层资源。
   *
   * @return 底层资源
   */
  @Override
  public Resource getResource() {
    return resource;
  }
}
