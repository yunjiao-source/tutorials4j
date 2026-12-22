package tutorials4j.service.test.controller;

import lombok.RequiredArgsConstructor;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tutorials4j.feature.oss.api.OssApiClient;
import tutorials4j.toolkit.core.model.UploadParams;
import tutorials4j.toolkit.core.web.SimpleMultipartFile;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("oss")
@RequiredArgsConstructor
public class TestOssController {
  private final OssApiClient ossApiClient;

  @PostMapping("upload")
  public FileInfo upload() {
    Resource demoJpg = new ClassPathResource("files/demo.jpg");
    MultipartFile file =
        new SimpleMultipartFile("file", "demo.jpg", MediaType.IMAGE_JPEG_VALUE, demoJpg);

    UploadParams uploadParams = UploadParams.builder().isImageType(true).build();
    return ossApiClient.upload(file, uploadParams);
  }

  @GetMapping("download/{id}")
  public ResponseEntity<?> downloadFile(@PathVariable("id") String id) {
    return ossApiClient.downloadFile(id, true);
  }

  @GetMapping("query/{id}")
  public FileInfo fileInfo(@PathVariable("id") String id) {
    return ossApiClient.fileInfo(id);
  }
}
