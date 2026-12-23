package tutorials4j.toolkit.core.constant;

/**
 * 配置属性名称常量。
 *
 * <p>集中定义各模块在配置文件中的属性前缀，便于注解与代码中统一引用。
 *
 * @author YunJiao Yang
 */
public interface PropertyConsts {
  /** 功能开关属性名 */
  String PROPERTY_ENABLED = "enabled";

  /** 项目属性根前缀 */
  String PROPERTY_TUTORIALS4J = "tutorials4j";

  /** Toolkit 模块属性前缀 */
  String PROPERTY_TOOLKIT = PROPERTY_TUTORIALS4J + ".toolkit";

  /** IP 归属地属性前缀 */
  String PROPERTY_TOOLKIT_IP2REGION = PROPERTY_TOOLKIT + ".ip2region";

  /** XXL-JOB 属性前缀 */
  String PROPERTY_TOOLKIT_XXL_JOB = PROPERTY_TOOLKIT + ".xxl-job";

  /** 对象存储属性前缀 */
  String PROPERTY_TOOLKIT_OSS = PROPERTY_TOOLKIT + ".oss";

  /** 安全模块属性前缀 */
  String PROPERTY_TOOLKIT_SECURITY = PROPERTY_TOOLKIT + ".security";

  /** Sa-Token 属性前缀 */
  String PROPERTY_TOOLKIT_SECURITY_SA_TOKEN = PROPERTY_TOOLKIT_SECURITY + ".sa-token";

  /** 数据模块属性前缀 */
  String PROPERTY_TOOLKIT_DATA = PROPERTY_TOOLKIT + ".data";

  /** MyBatis-Plus 属性前缀 */
  String PROPERTY_TOOLKIT_DATA_MYBATIS_PLUS = PROPERTY_TOOLKIT_DATA + ".mybatis-plus";

  /** 缓存模块属性前缀 */
  String PROPERTY_TOOLKIT_CACHE = PROPERTY_TOOLKIT + ".cache";

  /** Caffeine 本地缓存属性前缀 */
  String PROPERTY_TOOLKIT_CACHE_CAFFEINE = PROPERTY_TOOLKIT_CACHE + ".caffeine";

  /** Redis 缓存属性前缀 */
  String PROPERTY_TOOLKIT_CACHE_REDIS = PROPERTY_TOOLKIT_CACHE + ".redis";

  /** 功能特性属性前缀 */
  String PROPERTY_FEATURE = PROPERTY_TUTORIALS4J + ".feature";

  /** UPMS 功能属性前缀 */
  String PROPERTY_FEATURE_UPMS = PROPERTY_FEATURE + ".upms";

  /** 服务集成属性前缀 */
  String PROPERTY_SERVICE = PROPERTY_TUTORIALS4J + ".service";

  /** UPMS 服务属性前缀 */
  String PROPERTY_SERVICE_UPMS = PROPERTY_SERVICE + ".upms";

  /** AI 服务属性前缀 */
  String PROPERTY_SERVICE_AI = PROPERTY_SERVICE + ".ai";
}
