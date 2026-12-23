package tutorials4j.feature.oss.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.feature.oss.repository.FilePartDetailRepository;
import tutorials4j.feature.oss.service.FileDetailQuery;
import tutorials4j.feature.oss.service.FileDetailService;
import tutorials4j.feature.oss.util.FileStorageSpringEntityConvert;

/**
 * 对象存储文件查询控制器，提供文件详情、分片信息与分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/oss/query")
@RequiredArgsConstructor
public class OssQueryController {
  private final FileDetailService fileDetailService;
  private final FilePartDetailRepository filePartDetailRepository;

  /**
   * 查询文件详情。
   *
   * @param id 文件 ID
   * @return 文件信息
   */
  @GetMapping("{id}")
  public FileInfo fileInfo(@PathVariable("id") String id) {
    FileDetailEntity entity = fileDetailService.fetchById(id);
    return FileStorageSpringEntityConvert.convert(entity);
  }

  /**
   * 查询指定文件的分片信息。
   *
   * @param id 文件 ID
   * @return 分片信息列表
   */
  @GetMapping("{id}/part")
  public List<FilePartInfo> filePartInfos(@PathVariable("id") String id) {
    FileDetailEntity entity = fileDetailService.fetchById(id);
    List<FilePartInfo> filePartInfos =
        filePartDetailRepository.findByUploadId(entity.getUploadId()).stream()
            .map(FileStorageSpringEntityConvert::convert)
            .toList();
    return filePartInfos;
  }

  /**
   * 分页查询文件信息。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 文件信息分页结果
   */
  @GetMapping("page")
  public PagedModel<FileInfo> findPage(FileDetailQuery query, Pageable pageable) {
    Page<FileDetailEntity> page = fileDetailService.findByPage(query, pageable);
    return new PagedModel<>(page.map(FileStorageSpringEntityConvert::convert));
  }
}
