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
@Tag(name = "对象存储-文件上传", description = "上传单个文件到对象存储平台，并返回上传后的文件元数据。")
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
  @Operation(
      summary = "上传单个文件",
      description =
          "接收单个 multipart/form-data 文件与通过 @ModelAttribute 绑定的 UploadParams，委托"
              + " OssComponent.upload(file, params) 完成上传。上传时由"
              + " OssProperties.getRandomFolder().randomPath(\"/\") 生成随机存储目录；UploadParams.platform"
              + " 非空白时指定存储平台（否则使用 x-file-storage 默认平台），objectId、objectType 非空白时"
              + " 分别设置文件所属对象的 ID 与类型，saveFilename 非空白时指定保存文件名（否则由"
              + " x-file-storage 决定）；isImageType 为 true 时按 thWidth/thHeight 生成缩略图。开启 debug"
              + " 日志时注册上传进度监听。注意：此处 UploadParams 由 @ModelAttribute 直接绑定，不经过"
              + " UploadParams.Builder，因此 isImageType 对应的 Builder 默认缩略图尺寸 200x150 不会自动填充，"
              + "需显式提供 thWidth/thHeight。上传完成后 OssComponent 校验返回的 FileInfo 非空，为空则抛出"
              + " OssErrorCode.FILE_UPLOAD_OSS_FAIL 对应的 ErrorCodeException（HTTP 422），否则返回 FileInfo。")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "上传成功后的文件信息（FileInfo）。",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = FileInfo.class))),
    @ApiResponse(
        responseCode = "400",
        description = "上传参数绑定失败，例如 isImageType 不是合法的布尔值，或 thWidth/thHeight 不是合法整数。"),
    @ApiResponse(
        responseCode = "422",
        description =
            "上传失败：OssComponent.upload 未获得 FileInfo 时抛出 OssErrorCode.FILE_UPLOAD_OSS_FAIL 对应的"
                + " ErrorCodeException。")
  })
  @PostMapping("/single")
  public FileInfo upload(
      @Parameter(
              description = "要上传的单个文件，以 multipart/form-data 提交",
              required = true,
              example = "avatar.png")
          MultipartFile file,
      @ModelAttribute UploadParams params) {
    return ossComponent.upload(file, params);
  }
}
