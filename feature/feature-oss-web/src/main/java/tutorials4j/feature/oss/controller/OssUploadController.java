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
 * TODO
 *
 * @author Yun Jiao
 */
@Slf4j
@RestController
@RequestMapping("/oss/upload")
@RequiredArgsConstructor
public class OssUploadController {
  private final OssComponent ossComponent;

  @PostMapping("/single")
  public FileInfo upload(MultipartFile file, @ModelAttribute UploadParams params) {
    return ossComponent.upload(file, params);
  }
}
