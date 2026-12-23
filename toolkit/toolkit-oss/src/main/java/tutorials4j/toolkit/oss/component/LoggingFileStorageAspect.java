package tutorials4j.toolkit.oss.component;

import cn.hutool.core.util.ArrayUtil;
import java.io.InputStream;
import java.util.Date;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.UploadPretreatment;
import org.dromara.x.file.storage.core.aspect.AbortMultipartUploadAspectChain;
import org.dromara.x.file.storage.core.aspect.CompleteMultipartUploadAspectChain;
import org.dromara.x.file.storage.core.aspect.CopyAspectChain;
import org.dromara.x.file.storage.core.aspect.DeleteAspectChain;
import org.dromara.x.file.storage.core.aspect.DownloadAspectChain;
import org.dromara.x.file.storage.core.aspect.DownloadThAspectChain;
import org.dromara.x.file.storage.core.aspect.ExistsAspectChain;
import org.dromara.x.file.storage.core.aspect.FileStorageAspect;
import org.dromara.x.file.storage.core.aspect.GeneratePresignedUrlAspectChain;
import org.dromara.x.file.storage.core.aspect.GenerateThPresignedUrlAspectChain;
import org.dromara.x.file.storage.core.aspect.InitiateMultipartUploadAspectChain;
import org.dromara.x.file.storage.core.aspect.InvokeAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportAclAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportMetadataAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportMultipartUploadAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportPresignedUrlAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportSameCopyAspectChain;
import org.dromara.x.file.storage.core.aspect.IsSupportSameMoveAspectChain;
import org.dromara.x.file.storage.core.aspect.ListPartsAspectChain;
import org.dromara.x.file.storage.core.aspect.MoveAspectChain;
import org.dromara.x.file.storage.core.aspect.SameCopyAspectChain;
import org.dromara.x.file.storage.core.aspect.SameMoveAspectChain;
import org.dromara.x.file.storage.core.aspect.SetFileAclAspectChain;
import org.dromara.x.file.storage.core.aspect.SetThFileAclAspectChain;
import org.dromara.x.file.storage.core.aspect.UploadAspectChain;
import org.dromara.x.file.storage.core.aspect.UploadPartAspectChain;
import org.dromara.x.file.storage.core.copy.CopyPretreatment;
import org.dromara.x.file.storage.core.move.MovePretreatment;
import org.dromara.x.file.storage.core.platform.FileStorage;
import org.dromara.x.file.storage.core.presigned.GeneratePresignedUrlPretreatment;
import org.dromara.x.file.storage.core.presigned.GeneratePresignedUrlResult;
import org.dromara.x.file.storage.core.recorder.FileRecorder;
import org.dromara.x.file.storage.core.tika.ContentTypeDetect;
import org.dromara.x.file.storage.core.upload.AbortMultipartUploadPretreatment;
import org.dromara.x.file.storage.core.upload.CompleteMultipartUploadPretreatment;
import org.dromara.x.file.storage.core.upload.FilePartInfo;
import org.dromara.x.file.storage.core.upload.FilePartInfoList;
import org.dromara.x.file.storage.core.upload.InitiateMultipartUploadPretreatment;
import org.dromara.x.file.storage.core.upload.ListPartsPretreatment;
import org.dromara.x.file.storage.core.upload.MultipartUploadSupportInfo;
import org.dromara.x.file.storage.core.upload.UploadPartPretreatment;

/**
 * 文件存储日志切面，在文件上传、下载、复制、移动等操作前后输出调试日志。
 *
 * @author Yun Jiao
 */
@Slf4j
public class LoggingFileStorageAspect implements FileStorageAspect {

  /**
   * 上传文件并记录操作前后日志。
   *
   * @param chain 上传切面链
   * @param fileInfo 文件信息
   * @param pre 上传预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 上传后的文件信息，失败时可能为 {@code null}
   */
  @Override
  public FileInfo uploadAround(
      UploadAspectChain chain,
      FileInfo fileInfo,
      @SuppressWarnings("deprecation") UploadPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("上传文件 before -> {}", fileInfo);
    }
    fileInfo = chain.next(fileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("上传文件 after -> {}", fileInfo);
    }
    return fileInfo;
  }

  /**
   * 判断存储平台是否支持手动分片上传，并记录操作前后日志。
   *
   * @param chain 分片上传支持判断切面链
   * @param fileStorage 存储平台
   * @return 手动分片上传支持信息
   */
  @Override
  public MultipartUploadSupportInfo isSupportMultipartUpload(
      IsSupportMultipartUploadAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持手动分片上传 before -> {}", fileStorage.getPlatform());
    }
    MultipartUploadSupportInfo res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持手动分片上传 -> {}", res);
    }
    return res;
  }

  /**
   * 初始化手动分片上传并记录操作前后日志。
   *
   * @param chain 分片上传初始化切面链
   * @param fileInfo 文件信息
   * @param pre 分片上传初始化预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 初始化后的文件信息，失败时可能为 {@code null}
   */
  @Override
  public FileInfo initiateMultipartUploadAround(
      InitiateMultipartUploadAspectChain chain,
      FileInfo fileInfo,
      InitiateMultipartUploadPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-初始化 before -> {}", fileInfo);
    }
    fileInfo = chain.next(fileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-初始化 after -> {}", fileInfo);
    }
    return fileInfo;
  }

  /**
   * 上传手动分片，并记录操作前后日志。
   *
   * @param chain 分片上传切面链
   * @param pre 分片上传预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 上传后的分片信息
   */
  @Override
  public FilePartInfo uploadPart(
      UploadPartAspectChain chain,
      UploadPartPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-上传分片 before -> {}", pre.getFileInfo());
    }
    FilePartInfo filePartInfo = chain.next(pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-上传分片 after -> {}", filePartInfo);
    }
    return filePartInfo;
  }

  /**
   * 完成手动分片上传并记录操作前后日志。
   *
   * @param chain 分片上传完成切面链
   * @param pre 分片上传完成预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @param contentTypeDetect 内容类型探测器
   * @return 完成后的文件信息
   */
  @Override
  public FileInfo completeMultipartUploadAround(
      CompleteMultipartUploadAspectChain chain,
      CompleteMultipartUploadPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder,
      ContentTypeDetect contentTypeDetect) {
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-完成 before -> {}", pre.getFileInfo());
    }
    FileInfo fileInfo = chain.next(pre, fileStorage, fileRecorder, contentTypeDetect);
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-完成 after -> {}", fileInfo);
    }
    return fileInfo;
  }

  /**
   * 取消手动分片上传并记录操作前后日志。
   *
   * @param chain 分片上传取消切面链
   * @param pre 分片上传取消预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 取消后的文件信息
   */
  @Override
  public FileInfo abortMultipartUploadAround(
      AbortMultipartUploadAspectChain chain,
      AbortMultipartUploadPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-取消 before -> {}", pre.getFileInfo());
    }
    FileInfo fileInfo = chain.next(pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-取消 after -> {}", fileInfo);
    }
    return fileInfo;
  }

  /**
   * 列举手动分片上传已上传的分片，并记录操作前后日志。
   *
   * @param chain 列举分片切面链
   * @param pre 列举分片预处理参数
   * @param fileStorage 存储平台
   * @return 已上传分片信息列表
   */
  @Override
  public FilePartInfoList listParts(
      ListPartsAspectChain chain, ListPartsPretreatment pre, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-列举已上传的分片 before -> {}", pre.getFileInfo());
    }
    FilePartInfoList list = chain.next(pre, fileStorage);

    if (log.isDebugEnabled()) {
      log.debug("手动分片上传-列举已上传的分片 after -> {}", list);
    }
    return list;
  }

  /**
   * 删除文件并记录操作前后日志。
   *
   * @param chain 删除切面链
   * @param fileInfo 文件信息
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 删除成功返回 {@code true}
   */
  @Override
  public boolean deleteAround(
      DeleteAspectChain chain,
      FileInfo fileInfo,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("删除文件 before -> {}", fileInfo);
    }
    boolean res = chain.next(fileInfo, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("删除文件 after -> {}", res);
    }
    return res;
  }

  /**
   * 判断文件是否存在，并记录操作前后日志。
   *
   * @param chain 文件存在性判断切面链
   * @param fileInfo 文件信息
   * @param fileStorage 存储平台
   * @return 文件存在返回 {@code true}
   */
  @Override
  public boolean existsAround(ExistsAspectChain chain, FileInfo fileInfo, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("文件是否存在 before -> {}", fileInfo);
    }
    boolean res = chain.next(fileInfo, fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("文件是否存在 after -> {}", res);
    }
    return res;
  }

  /**
   * 下载文件并记录操作前后日志。
   *
   * @param chain 下载切面链
   * @param fileInfo 文件信息
   * @param fileStorage 存储平台
   * @param consumer 输入流消费回调
   */
  @Override
  public void downloadAround(
      DownloadAspectChain chain,
      FileInfo fileInfo,
      FileStorage fileStorage,
      Consumer<InputStream> consumer) {
    if (log.isDebugEnabled()) {
      log.debug("下载文件 before -> {}", fileInfo);
    }
    chain.next(fileInfo, fileStorage, consumer);

    if (log.isDebugEnabled()) {
      log.debug("下载文件 after -> {}", fileInfo);
    }
  }

  /**
   * 下载缩略图文件并记录操作前后日志。
   *
   * @param chain 缩略图下载切面链
   * @param fileInfo 文件信息
   * @param fileStorage 存储平台
   * @param consumer 输入流消费回调
   */
  @Override
  public void downloadThAround(
      DownloadThAspectChain chain,
      FileInfo fileInfo,
      FileStorage fileStorage,
      Consumer<InputStream> consumer) {
    if (log.isDebugEnabled()) {
      log.debug("下载缩略图文件 before -> {}", fileInfo);
    }
    chain.next(fileInfo, fileStorage, consumer);
    if (log.isDebugEnabled()) {
      log.debug("下载缩略图文件 after -> {}", fileInfo);
    }
  }

  /**
   * 判断存储平台是否支持生成签名访问 URL，并记录操作前后日志。
   *
   * @param chain 签名 URL 支持判断切面链
   * @param fileStorage 存储平台
   * @return 支持时返回 {@code true}
   */
  @Override
  public boolean isSupportPresignedUrlAround(
      IsSupportPresignedUrlAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持对文件生成可以签名访问的 URL before -> {}", fileStorage.getPlatform());
    }
    boolean res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持对文件生成可以签名访问的 URL -> {}", res);
    }
    return res;
  }

  /**
   * 为文件生成签名访问 URL，并记录操作前后日志。
   *
   * @param chain 签名 URL 生成切面链
   * @param pre 签名 URL 生成预处理参数
   * @param fileStorage 存储平台
   * @return 签名访问 URL 生成结果，无法生成时为 {@code null}
   */
  @Override
  public GeneratePresignedUrlResult generatePresignedUrlAround(
      GeneratePresignedUrlAspectChain chain,
      GeneratePresignedUrlPretreatment pre,
      FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("对文件生成可以签名访问的 URL before -> {}", pre);
    }
    GeneratePresignedUrlResult res = chain.next(pre, fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("对文件生成可以签名访问的 URL after -> {}", res);
    }
    return res;
  }

  /**
   * 为缩略图文件生成签名访问 URL，并记录操作前后日志。
   *
   * @param chain 缩略图签名 URL 生成切面链
   * @param fileInfo 文件信息
   * @param expiration 过期时间
   * @param fileStorage 存储平台
   * @return 签名访问 URL，无法生成时为 {@code null}
   */
  @Override
  public String generateThPresignedUrlAround(
      GenerateThPresignedUrlAspectChain chain,
      FileInfo fileInfo,
      Date expiration,
      FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("对缩略图文件生成可以签名访问的 URL before -> {}", fileInfo);
    }
    String res = chain.next(fileInfo, expiration, fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("对缩略图文件生成可以签名访问的 URL after -> {}", res);
    }
    return res;
  }

  /**
   * 判断存储平台是否支持文件访问控制列表，并记录操作前后日志。
   *
   * @param chain 访问控制列表支持判断切面链
   * @param fileStorage 存储平台
   * @return 支持时返回 {@code true}
   */
  @Override
  public boolean isSupportAclAround(IsSupportAclAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持文件的访问控制列表 before -> {}", fileStorage.getPlatform());
    }
    boolean res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持文件的访问控制列表 -> {}", res);
    }
    return res;
  }

  /**
   * 设置文件访问控制列表，并记录操作前后日志。
   *
   * @param chain 访问控制列表设置切面链
   * @param fileInfo 文件信息
   * @param acl 访问控制列表
   * @param fileStorage 存储平台
   * @return 设置成功返回 {@code true}
   */
  @Override
  public boolean setFileAcl(
      SetFileAclAspectChain chain, FileInfo fileInfo, Object acl, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("设置文件的访问控制列表 before -> {}", fileInfo);
    }
    boolean res = chain.next(fileInfo, acl, fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("设置文件的访问控制列表 URL after -> {}", res);
    }
    return res;
  }

  /**
   * 设置缩略图文件访问控制列表，并记录操作前后日志。
   *
   * @param chain 缩略图访问控制列表设置切面链
   * @param fileInfo 文件信息
   * @param acl 访问控制列表
   * @param fileStorage 存储平台
   * @return 设置成功返回 {@code true}
   */
  @Override
  public boolean setThFileAcl(
      SetThFileAclAspectChain chain, FileInfo fileInfo, Object acl, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("设置缩略图文件的访问控制列表 before -> {}", fileInfo);
    }
    boolean res = chain.next(fileInfo, acl, fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("设置缩略图文件的访问控制列表 URL after -> {}", res);
    }
    return res;
  }

  /**
   * 判断存储平台是否支持 Metadata，并记录操作前后日志。
   *
   * @param chain Metadata 支持判断切面链
   * @param fileStorage 存储平台
   * @return 支持时返回 {@code true}
   */
  @Override
  public boolean isSupportMetadataAround(
      IsSupportMetadataAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持 Metadata before -> {}", fileStorage.getPlatform());
    }
    boolean res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持 Metadata -> {}", res);
    }
    return res;
  }

  /**
   * 判断存储平台是否支持同平台复制，并记录操作前后日志。
   *
   * @param chain 同平台复制支持判断切面链
   * @param fileStorage 存储平台
   * @return 支持时返回 {@code true}
   */
  @Override
  public boolean isSupportSameCopyAround(
      IsSupportSameCopyAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持同存储平台复制 before -> {}", fileStorage.getPlatform());
    }
    boolean res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持同存储平台复制 -> {}", res);
    }
    return res;
  }

  /**
   * 同存储平台复制文件并记录操作前后日志。
   *
   * @param chain 同平台复制切面链
   * @param srcFileInfo 源文件信息
   * @param destFileInfo 目标文件信息
   * @param pre 复制预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 复制后的目标文件信息
   */
  @Override
  public FileInfo sameCopyAround(
      SameCopyAspectChain chain,
      FileInfo srcFileInfo,
      FileInfo destFileInfo,
      CopyPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("同存储平台复制文件 before -> srcFileInfo：{}，destFileInfo：{}", srcFileInfo, destFileInfo);
    }
    destFileInfo = chain.next(srcFileInfo, destFileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("同存储平台复制文件 after -> srcFileInfo：{}，destFileInfo：{}", srcFileInfo, destFileInfo);
    }
    return destFileInfo;
  }

  /**
   * 复制文件并记录操作前后日志。
   *
   * @param chain 复制切面链
   * @param srcFileInfo 源文件信息
   * @param pre 复制预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 复制后的文件信息
   */
  @Override
  public FileInfo copyAround(
      CopyAspectChain chain,
      FileInfo srcFileInfo,
      CopyPretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("复制文件 before -> {}", srcFileInfo);
    }
    srcFileInfo = chain.next(srcFileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("复制文件 after -> {}", srcFileInfo);
    }
    return srcFileInfo;
  }

  /**
   * 判断存储平台是否支持同平台移动，并记录操作前后日志。
   *
   * @param chain 同平台移动支持判断切面链
   * @param fileStorage 存储平台
   * @return 支持时返回 {@code true}
   */
  @Override
  public boolean isSupportSameMoveAround(
      IsSupportSameMoveAspectChain chain, FileStorage fileStorage) {
    if (log.isDebugEnabled()) {
      log.debug("是否支持同存储平台移动 before -> {}", fileStorage.getPlatform());
    }
    boolean res = chain.next(fileStorage);
    if (log.isDebugEnabled()) {
      log.debug("是否支持同存储平台移动 -> {}", res);
    }
    return res;
  }

  /**
   * 同存储平台移动文件并记录操作前后日志。
   *
   * @param chain 同平台移动切面链
   * @param srcFileInfo 源文件信息
   * @param destFileInfo 目标文件信息
   * @param pre 移动预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 移动后的目标文件信息
   */
  @Override
  public FileInfo sameMoveAround(
      SameMoveAspectChain chain,
      FileInfo srcFileInfo,
      FileInfo destFileInfo,
      MovePretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug(
          "同存储平台复制文件 before -> srcFileInfo：{}，destFileInfo：{}", srcFileInfo, pre.getFileInfo());
    }
    destFileInfo = chain.next(srcFileInfo, destFileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("同存储平台复制文件 after -> srcFileInfo：{}，destFileInfo：{}", srcFileInfo, destFileInfo);
    }
    return destFileInfo;
  }

  /**
   * 移动文件并记录操作前后日志。
   *
   * @param chain 移动切面链
   * @param srcFileInfo 源文件信息
   * @param pre 移动预处理参数
   * @param fileStorage 存储平台
   * @param fileRecorder 文件记录器
   * @return 移动后的文件信息
   */
  @Override
  public FileInfo moveAround(
      MoveAspectChain chain,
      FileInfo srcFileInfo,
      MovePretreatment pre,
      FileStorage fileStorage,
      FileRecorder fileRecorder) {
    if (log.isDebugEnabled()) {
      log.debug("复制文件 before -> {}", srcFileInfo);
    }
    srcFileInfo = chain.next(srcFileInfo, pre, fileStorage, fileRecorder);
    if (log.isDebugEnabled()) {
      log.debug("复制文件 after -> {}", srcFileInfo);
    }
    return srcFileInfo;
  }

  /**
   * 通过反射调用指定存储平台的方法，并记录操作前后日志。
   *
   * @param chain 反射调用切面链
   * @param fileStorage 存储平台
   * @param method 方法名
   * @param args 方法参数
   * @param <T> 返回值类型
   * @return 方法调用结果
   */
  @Override
  public <T> T invoke(
      InvokeAspectChain chain, FileStorage fileStorage, String method, Object[] args) {
    if (log.isDebugEnabled()) {
      log.debug(
          "通过反射调用指定存储平台的方法 before -> {}.{}({})",
          fileStorage.getPlatform(),
          method,
          ArrayUtil.join(args, ", "));
    }
    T res = chain.next(fileStorage, method, args);
    if (log.isDebugEnabled()) {
      log.debug("通过反射调用指定存储平台的方法 before -> {}", res);
    }
    return res;
  }
}
