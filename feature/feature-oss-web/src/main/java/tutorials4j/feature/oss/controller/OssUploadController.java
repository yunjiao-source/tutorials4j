package tutorials4j.feature.oss.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tutorials4j.toolkit.core.model.UploadParams;
import tutorials4j.toolkit.oss.component.OssComponent;

/**
 * 对象存储文件上传控制器，提供单文件上传接口。
 *
 * @author Yun Jiao
 */
@Slf4j
@RestController
@RequestMapping("/oss/upload")
@RequiredArgsConstructor
public class OssUploadController {
  private final OssComponent ossComponent;

  /**
   * 上传单个文件。
   *
   * @param file 上传的文件
   * @param params 上传参数
   * @return 保存后的文件信息
   */
  @PostMapping("/single")
  public FileInfo upload(MultipartFile file, @ModelAttribute UploadParams params) {
    return ossComponent.upload(file, params);
  }
}
