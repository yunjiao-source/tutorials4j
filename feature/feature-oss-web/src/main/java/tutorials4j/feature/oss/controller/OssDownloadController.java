package tutorials4j.feature.oss.controller;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.feature.oss.service.FileDetailService;
import tutorials4j.feature.oss.util.FileStorageSpringEntityConvert;
import tutorials4j.toolkit.oss.component.SimpleProgressListener;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Slf4j
@RestController
@RequestMapping("/oss/download")
@RequiredArgsConstructor
public class OssDownloadController {
  private final FileDetailService fileDetailService;
  private final FileStorageService fileStorageService;

  @GetMapping("/{id}")
  public ResponseEntity<?> downloadFile(
      @PathVariable("id") String id, @RequestParam(defaultValue = "false") boolean preview) {
    // 1. 从数据库获取文件记录
    FileDetailEntity entity = fileDetailService.fetchById(id);
    // 2. 转换为FileInfo对象，用于文件存储服务
    FileInfo fileInfo = FileStorageSpringEntityConvert.convert(entity);
    // 3. 从存储平台下载文件字节（带进度监听，仅在debug级别启用）
    byte[] data =
        fileStorageService
            .download(fileInfo)
            .setProgressListener(log.isDebugEnabled(), SimpleProgressListener.downloadListener())
            .bytes();

    // 4. 设置响应头
    HttpHeaders headers = new HttpHeaders();
    MediaType mediaType = MediaType.parseMediaType(fileInfo.getContentType());
    MediaType utf8MediaType = new MediaType(mediaType, StandardCharsets.UTF_8);
    headers.setContentType(utf8MediaType);

    String filename = fileInfo.getOriginalFilename();
    ContentDisposition disposition;
    if (preview) {
      // 预览模式：inline，浏览器尝试直接渲染
      disposition =
          ContentDisposition.builder("inline").filename(filename, StandardCharsets.UTF_8).build();
    } else {
      // 下载模式：attachment，强制下载
      disposition =
          ContentDisposition.builder("attachment")
              .filename(filename, StandardCharsets.UTF_8)
              .build();
    }
    headers.setContentDisposition(disposition);

    return ResponseEntity.ok().headers(headers).body(data);
  }
}
