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
 * TODO
 *
 * @author Yun Jiao
 */
public class SimpleMultipartFile implements MultipartFile {

  private final String name;
  private final String originalFilename;
  private final String contentType;
  private final Resource resource;
  private byte[] cachedBytes;

  public SimpleMultipartFile(
      String name, String originalFilename, String contentType, Resource resource) {
    this.name = name;
    this.originalFilename = originalFilename;
    this.contentType = contentType;
    this.resource = resource;
  }

  public SimpleMultipartFile(String name, String contentType, Resource resource) {
    this(name, resource.getFilename(), contentType, resource);
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getOriginalFilename() {
    return originalFilename;
  }

  @Override
  public String getContentType() {
    return contentType;
  }

  @Override
  public boolean isEmpty() {
    return getSize() == 0;
  }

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

  @Override
  public byte[] getBytes() throws IOException {
    if (cachedBytes == null) {
      cachedBytes = resource.getContentAsByteArray();
    }
    return cachedBytes;
  }

  @Override
  public InputStream getInputStream() throws IOException {
    return new ByteArrayInputStream(getBytes());
  }

  @Override
  public void transferTo(File dest) throws IOException {
    Files.write(dest.toPath(), getBytes());
  }

  @Override
  public Resource getResource() {
    return resource;
  }
}
