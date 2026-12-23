package tutorials4j.feature.basic.model;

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
@Getter
@Setter
public class CompanyVO extends BasicVO {
  /** 组织机构编码 */
  private String organizeCode;

  /** 公司名称 */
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
