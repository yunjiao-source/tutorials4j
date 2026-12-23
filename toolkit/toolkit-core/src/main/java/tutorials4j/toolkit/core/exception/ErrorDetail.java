package tutorials4j.toolkit.core.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 错误详情。
 *
 * <p>描述一次异常处理结果的错误码、链路 ID、异常类名、字段校验错误、堆栈与附加参数， 通常作为 Web 错误响应的详细信息返回。
 *
 * @author YunJiao Yang
 */
@Data
@Accessors(chain = true)
public class ErrorDetail {

  /** 错误发生时间 */
  private Instant timestamp;

  /** 错误码 */
  private String code;

  /** 链路追踪 ID */
  private String traceId;

  /** 异常类全限定名 */
  private String className;

  /** 字段校验错误，键为字段名、值为错误消息 */
  private Map<String, String> fieldErrors = new LinkedHashMap<>();

  /** 异常堆栈 */
  private StackTraceElement[] stackTrace;

  /** 附加参数 */
  private Map<String, Object> params = new LinkedHashMap<>();

  /**
   * 添加字段校验错误。
   *
   * @param code 字段名
   * @param error 错误消息
   */
  public void addFieldError(String code, String error) {
    fieldErrors.put(code, error);
  }

  /**
   * 添加附加参数。
   *
   * @param code 参数名
   * @param value 参数值
   */
  public void addParam(String code, Object value) {
    params.put(code, value);
  }
}
