package tutorials4j.toolkit.json.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.ObjectMapper;
import tutorials4j.toolkit.json.component.JsonTypeWhiteListLoader;
import tutorials4j.toolkit.json.component.ObjectMapperCreator;
import tutorials4j.toolkit.json.component.ToolkitSimpleModule;
import tutorials4j.toolkit.json.util.JacksonUtils;

/**
 * JSON 工具包自动配置，注册 {@link ToolkitSimpleModule}、{@link ObjectMapperCreator}、 {@link JacksonUtils} 与
 * {@link JsonTypeWhiteListLoader} 等 Bean。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
public class JsonToolkitAutoConfiguration {
  /** 输出 JSON 自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-JSON] Json Toolkit Auto Configuration");
  }

  /**
   * 注册工具包自定义的 Jackson 模块。
   *
   * @return 工具包自定义 Jackson 模块
   */
  @Bean
  ToolkitSimpleModule toolkitSimpleModule() {
    log.trace("[TOOLKIT-JSON] Toolkit Simple Module");
    return new ToolkitSimpleModule();
  }

  /**
   * 注册 ObjectMapper 创建器。
   *
   * @param objectMapper 容器中的 ObjectMapper 实例
   * @param jsonTypeWhiteListLoader JSON 类型白名单加载器
   * @return ObjectMapper 创建器
   */
  @Bean
  ObjectMapperCreator objectMapperCreator(
      ObjectMapper objectMapper, JsonTypeWhiteListLoader jsonTypeWhiteListLoader) {
    log.trace("[TOOLKIT-JSON] Object Mapper Creator");
    return new ObjectMapperCreator(objectMapper, jsonTypeWhiteListLoader);
  }

  /**
   * 注册并初始化 Jackson 工具类单例。
   *
   * @param objectMapperCreator ObjectMapper 创建器
   * @return 已注入 ObjectMapper 的 Jackson 工具类静态单例
   */
  @Bean
  JacksonUtils jackson2Utils(ObjectMapperCreator objectMapperCreator) {
    log.trace("[TOOLKIT-JSON] Jackson2 Utils");
    JacksonUtils.instance.setObjectMapper(objectMapperCreator.getObjectMapper());
    return JacksonUtils.instance;
  }

  /**
   * 注册 JSON 类型白名单加载器。
   *
   * @return JSON 类型白名单加载器
   */
  @Bean
  JsonTypeWhiteListLoader jsonTypeWhiteListLoader() {
    log.trace("[TOOLKIT-JSON] Json Type White List Loader");
    return new JsonTypeWhiteListLoader();
  }
}
