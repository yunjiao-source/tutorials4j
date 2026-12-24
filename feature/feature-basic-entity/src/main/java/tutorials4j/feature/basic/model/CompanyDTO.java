package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 公司创建或更新参数，用于新增和修改公司信息。
 *
 * @author Yun Jiao
 */
@Schema(description = "公司创建或更新参数，用于新增和修改公司信息。")
@Data
public class CompanyDTO {
  /** 组织机构编码 */
  @NotBlank(message = "组织是必须的")
  @Schema(
      description = "组织机构编码，必填；对应数据库中的唯一约束，同一编码不能重复",
      example = "ORG-10001",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String organizeCode;

  /** 公司名称 */
  @NotBlank(message = "公司名称是必须的")
  @Schema(
      description = "公司名称，必填",
      example = "示例科技有限公司",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 公司简称 */
  @Schema(description = "公司简称", example = "示例科技")
  private String shortName;

  /** 公司性质 */
  @Schema(description = "公司性质", example = "有限责任公司")
  private String companyType;

  /** 所属行业 */
  @Schema(description = "所属行业", example = "软件和信息技术服务业")
  private String industry;

  /** 成立时间 */
  @Schema(description = "成立时间，ISO-8601 格式", example = "2015-06-18T00:00:00Z")
  private Instant establishmentDate;

  /** 公司电话 */
  @Schema(description = "公司电话", example = "010-12345678")
  private String phone;

  /** 公司传真 */
  @Schema(description = "公司传真", example = "010-87654321")
  private String fax;

  /** 公司主页 */
  @Schema(description = "公司主页", example = "https://www.example.com")
  private String website;

  /** 公司地址 */
  @Schema(description = "公司地址", example = "北京市海淀区示例路 1 号")
  private String address;

  /** 公司法人 */
  @Schema(description = "公司法人", example = "张三")
  private String legalRepresentative;

  /** 联系电话 */
  @Schema(description = "联系电话", example = "010-12345678")
  private String contactPhone;

  /** 联系手机 */
  @Schema(description = "联系手机", example = "13800000000")
  private String contactMobile;

  /** 联系邮箱 */
  @Schema(description = "联系邮箱", example = "contact@example.com")
  private String contactEmail;

  /** 开户银行 */
  @Schema(description = "开户银行", example = "中国工商银行北京分行")
  private String openingBank;

  /** 银行账户 */
  @Schema(description = "银行账户", example = "6222020000000000000")
  private String bankAccount;

  /** 经营范围 */
  @Schema(description = "经营范围", example = "软件开发；技术服务")
  private String businessScope;

  /** 数据保留标记 */
  @Schema(description = "数据保留标记，取值 no/yes；为 yes 时数据不允许删除", example = "no")
  private YesNoEnum reserved;

  /** 启用状态 */
  @Schema(description = "启用状态，取值 yes/no", example = "yes")
  private YesNoEnum enabled;
}
