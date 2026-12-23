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
 * 对象存储功能 HTTP 接口声明，供其他服务通过 Spring HTTP Interface 远程调用文件上传、查询与下载能力。
 *
 * @author Yun Jiao
 */
@HttpExchange
public interface OssApiClient {
  /**
   * 下载或预览指定文件。
   *
   * @param id 文件 ID
   * @param preview 为 {@code true} 时以内联方式预览，为 {@code false} 时作为附件下载
   * @return 文件内容响应，响应头包含内容类型与文件名
   */
  @GetExchange("oss/download/{id}")
  ResponseEntity<?> downloadFile(
      @PathVariable("id") String id, @RequestParam(defaultValue = "false") boolean preview);

  /**
   * 查询文件详情。
   *
   * @param id 文件 ID
   * @return 文件信息
   */
  @GetExchange("oss/query/{id}")
  FileInfo fileInfo(@PathVariable("id") String id);

  /**
   * 查询指定文件的分片信息。
   *
   * @param id 文件 ID
   * @return 分片信息列表
   */
  @GetExchange("oss/query/{id}/part")
  List<FilePartInfo> filePartInfos(@PathVariable("id") String id);

  /**
   * 上传单个文件。
   *
   * @param file 上传的文件
   * @param params 上传参数
   * @return 保存后的文件信息
   */
  @PostExchange("oss/upload/single")
  FileInfo upload(MultipartFile file, @ModelAttribute UploadParams params);
}
