package tutorials4j.feature.oss.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.feature.oss.service.FileDetailService;
import tutorials4j.feature.oss.util.FileStorageSpringEntityConvert;
import tutorials4j.toolkit.oss.component.OssComponent;

/**
 * 对象存储文件下载控制器，支持按文件 ID 下载或预览文件。
 *
 * @author Yun Jiao
 */
@Slf4j
@RestController
@RequestMapping("/oss/download")
@RequiredArgsConstructor
public class OssDownloadController {
  private final FileDetailService fileDetailService;
  private final OssComponent ossComponent;

  /**
   * 下载或预览指定文件。
   *
   * @param id 文件 ID
   * @param preview 为 {@code true} 时以内联方式预览，为 {@code false} 时作为附件下载
   * @return 包含文件内容及下载响应头的响应
   */
  @GetMapping("/{id}")
  public ResponseEntity<?> downloadFile(
      @PathVariable("id") String id, @RequestParam(defaultValue = "false") boolean preview) {
    // 1. 从数据库获取文件记录
    FileDetailEntity entity = fileDetailService.fetchById(id);
    // 2. 转换为FileInfo对象，用于文件存储服务
    FileInfo fileInfo = FileStorageSpringEntityConvert.convert(entity);
    // 3. 从存储平台下载文件字节
    return ossComponent.download(fileInfo, preview);
  }
}
