package tutorials4j.feature.oss.api;

import java.util.List;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import tutorials4j.toolkit.core.model.UploadParams;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@HttpExchange
public interface OssApiClient {
  @GetExchange("oss/download/{id}")
  ResponseEntity<?> downloadFile(
      @PathVariable("id") String id, @RequestParam(defaultValue = "false") boolean preview);

  @GetExchange("oss/query/{id}")
  FileInfo fileInfo(@PathVariable("id") String id);

  @GetExchange("oss/query/{id}/part")
  List<FilePartInfo> filePartInfos(@PathVariable("id") String id);

  @PostExchange("oss/upload/single")
  FileInfo upload(MultipartFile file, @ModelAttribute UploadParams params);
}
