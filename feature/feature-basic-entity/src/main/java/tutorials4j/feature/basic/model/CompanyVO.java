package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.basic.entity.CompanyEntity;

/**
 * 公司视图对象，用于返回公司信息，并提供从实体转换的方法。
 *
 * @author Yun Jiao
 */
@Schema(description = "公司视图对象，包含公司基础信息及继承自 BasicVO 的保留标记、启用状态，并提供从 CompanyEntity 转换的方法。")
@Getter
@Setter
public class CompanyVO extends BasicVO {
  /** 组织机构编码 */
  @Schema(description = "组织机构编码", example = "ORG-10001")
  private String organizeCode;

  /** 公司名称 */
  @Schema(description = "公司名称", example = "示例科技有限公司")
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

  /**
   * 将公司实体转换为公司视图对象。
   *
   * @param entity 公司实体
   * @return 公司视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static CompanyVO of(CompanyEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    CompanyVO vo = new CompanyVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }
}
