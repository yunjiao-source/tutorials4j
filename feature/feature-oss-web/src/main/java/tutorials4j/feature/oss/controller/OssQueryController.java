package tutorials4j.feature.oss.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.MediaType;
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
@Tag(name = "对象存储-文件查询", description = "提供对象存储文件详情、分片信息以及文件分页查询接口。")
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
  @Operation(
      summary = "查询文件详情",
      description =
          "根据文件 ID 调用 FileDetailService.fetchById 从数据库读取文件记录，记录不存在时抛出"
              + " ErrorCodeException（HTTP 422）；再通过 FileStorageSpringEntityConvert.convert 将"
              + " FileDetailEntity 转换为 FileInfo 返回，该过程只读取数据库记录，不访问存储平台。")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "文件详情（FileInfo）。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = FileInfo.class))),
    @ApiResponse(
        responseCode = "422",
        description = "文件记录不存在：FileDetailService.fetchById 抛出 ErrorCodeException。")
  })
  @GetMapping("{id}")
  public FileInfo fileInfo(
      @Parameter(
              description = "文件 ID（FileDetailEntity 主键）",
              required = true,
              example = "1900000000000000001")
          @PathVariable("id")
          String id) {
    FileDetailEntity entity = fileDetailService.fetchById(id);
    return FileStorageSpringEntityConvert.convert(entity);
  }

  /**
   * 查询指定文件的分片信息。
   *
   * @param id 文件 ID
   * @return 分片信息列表
   */
  @Operation(
      summary = "查询文件分片信息",
      description =
          "根据文件 ID 调用 FileDetailService.fetchById 从数据库读取文件记录，记录不存在时抛出"
              + " ErrorCodeException（HTTP 422）；随后取出文件记录的 uploadId，调用"
              + " FilePartDetailRepository.findByUploadId 查询 oss_file_part_detail 中同一上传 ID 的全部分片记录，"
              + "再逐条通过 FileStorageSpringEntityConvert 将 FilePartDetailEntity 转换为 FilePartInfo，"
              + "按仓库返回顺序组成列表。没有匹配分片时返回空列表；该接口只读取数据库分片记录，不访问存储平台。")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "指定文件的分片信息列表（FilePartInfo），无分片时为空列表。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = FilePartInfo.class)))),
    @ApiResponse(
        responseCode = "422",
        description = "文件记录不存在：FileDetailService.fetchById 抛出 ErrorCodeException。")
  })
  @GetMapping("{id}/part")
  public List<FilePartInfo> filePartInfos(
      @Parameter(
              description = "文件 ID（FileDetailEntity 主键），接口会根据该记录的 uploadId 查询分片",
              required = true,
              example = "1900000000000000001")
          @PathVariable("id")
          String id) {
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
  @Operation(
      summary = "分页查询文件",
      description =
          "接收 FileDetailQuery 查询条件与 Pageable 分页参数，调用 FileDetailService.findByPage；"
              + "该方法以 query.buildSpecification() 构建 JPA Specification，并以 pageable 调用"
              + " FileDetailRepository.findAll，再将返回的 Page<FileDetailEntity> 逐条通过"
              + " FileStorageSpringEntityConvert 转换为 FileInfo，最终包装为 PagedModel<FileInfo> 返回。"
              + "分页参数由 Spring Data 解析，支持 page（从 0 开始）、size 与 sort。"
              + "注意：当前 FileDetailQuery.addSpec() 为空实现，buildSpecification() 不会追加任何筛选条件，"
              + "因此 filename、platform、objectId、objectType、createTimeBegin、createTimeEnd 虽可被绑定，"
              + "但不会参与实际过滤，查询按无条件分页返回全部文件记录。")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "文件详情分页结果（PagedModel<FileInfo>，包含 content 与分页元数据）。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = PagedModel.class))),
    @ApiResponse(
        responseCode = "400",
        description =
            "查询参数绑定失败，例如 createTimeBegin、createTimeEnd 不是合法的 ISO-8601 时间，" + "或查询字段类型不匹配。")
  })
  @GetMapping("page")
  public PagedModel<FileInfo> findPage(FileDetailQuery query, Pageable pageable) {
    Page<FileDetailEntity> page = fileDetailService.findByPage(query, pageable);
    return new PagedModel<>(page.map(FileStorageSpringEntityConvert::convert));
  }
}
