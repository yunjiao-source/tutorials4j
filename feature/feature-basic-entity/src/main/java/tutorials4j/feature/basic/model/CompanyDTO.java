package tutorials4j.feature.basic.model;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 公司创建或更新参数，用于新增和修改公司信息。
 *
 * @author Yun Jiao
 */
@Data
public class CompanyDTO {
  /** 组织机构编码 */
  @NotBlank(message = "组织是必须的")
  private String organizeCode;

  /** 公司名称 */
  @NotBlank(message = "公司名称是必须的")
  private String name;

  /** 公司简称 */
  private String shortName;

  /** 公司性质 */
  private String companyType;

  /** 所属行业 */
  private String industry;

  /** 成立时间 */
  private Instant establishmentDate;

  /** 公司电话 */
  private String phone;

  /** 公司传真 */
  private String fax;

  /** 公司主页 */
  private String website;

  /** 公司地址 */
  private String address;

  /** 公司法人 */
  private String legalRepresentative;

  /** 联系电话 */
  private String contactPhone;

  /** 联系手机 */
  private String contactMobile;

  /** 联系邮箱 */
  private String contactEmail;

  /** 开户银行 */
  private String openingBank;

  /** 银行账户 */
  private String bankAccount;

  /** 经营范围 */
  private String businessScope;

  /** 数据保留标记 */
  private YesNoEnum reserved;

  /** 启用状态 */
  private YesNoEnum enabled;
}
