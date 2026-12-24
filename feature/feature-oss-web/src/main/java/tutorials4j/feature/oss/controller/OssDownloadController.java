package tutorials4j.feature.oss.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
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
import tutorials4j.toolkit.oss.component.OssComponent;

/**
 * 对象存储文件下载控制器，支持按文件 ID 下载或预览文件。
 *
 * @author Yun Jiao
 */
@Slf4j
@Tag(name = "对象存储-文件下载", description = "按文件 ID 从数据库读取文件记录，并从存储平台读取文件字节，支持内联预览或作为附件下载。")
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
  @Operation(
      summary = "下载或预览文件",
      description =
          "根据路径中的文件 ID 调用 FileDetailService.fetchById 从数据库读取文件记录，记录不存在时抛出"
              + " ErrorCodeException（HTTP 422）；随后通过 FileStorageSpringEntityConvert 将 FileDetailEntity"
              + " 转换为 FileInfo，并交给 OssComponent.download 从文件记录对应的存储平台读取完整文件字节。"
              + "响应体为文件字节流，Content-Type 取自文件记录的 MIME 类型并附加 UTF-8 字符集；preview 为 true"
              + " 时 Content-Disposition 使用 inline，浏览器尝试内联显示；preview 为 false（默认）时使用"
              + " attachment 并携带 UTF-8 编码的原始文件名，作为附件下载。")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description =
            "文件字节流。Content-Type 由文件记录的 MIME 类型动态决定并附加 UTF-8 字符集；"
                + "Content-Disposition 由 preview 决定为 inline（预览）或 attachment（下载）。",
        content =
            @Content(
                mediaType = MediaType.ALL_VALUE,
                schema = @Schema(type = "string", format = "binary"))),
    @ApiResponse(
        responseCode = "422",
        description = "文件记录不存在：FileDetailService.fetchById 抛出 ErrorCodeException。")
  })
  @GetMapping("/{id}")
  public ResponseEntity<?> downloadFile(
      @Parameter(
              description = "文件 ID（FileDetailEntity 主键）",
              required = true,
              example = "1900000000000000001")
          @PathVariable("id")
          String id,
      @Parameter(
              description =
                  "是否内联预览：true 时 Content-Disposition 为 inline，浏览器尝试直接显示；"
                      + "false（默认）时作为 attachment 附件下载。",
              required = false,
              example = "false")
          @RequestParam(defaultValue = "false")
          boolean preview) {
    // 1. 从数据库获取文件记录
    FileDetailEntity entity = fileDetailService.fetchById(id);
    // 2. 转换为FileInfo对象，用于文件存储服务
    FileInfo fileInfo = FileStorageSpringEntityConvert.convert(entity);
    // 3. 从存储平台下载文件字节
    return ossComponent.download(fileInfo, preview);
  }
}
