package tutorials4j.toolkit.data.mybatisplus.autoconfigure;

import com.baomidou.mybatisplus.annotation.DbType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * MyBatis-Plus 数据工具包配置属性。
 *
 * @author YunJiao Yang
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_DATA_MYBATIS_PLUS)
public class MybatisPlusDataToolkitProperties {
  /** 分页插件使用的数据库类型，默认 {@link DbType#MYSQL}。 */
  private DbType dbType = DbType.MYSQL;
}
