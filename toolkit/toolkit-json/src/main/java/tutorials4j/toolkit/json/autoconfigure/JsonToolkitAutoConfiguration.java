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
 * TODO
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
public class JsonToolkitAutoConfiguration {
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-JSON] Json Toolkit Auto Configuration");
  }

  @Bean
  ToolkitSimpleModule toolkitSimpleModule() {
    log.trace("[TOOLKIT-JSON] Toolkit Simple Module");
    return new ToolkitSimpleModule();
  }

  @Bean
  ObjectMapperCreator objectMapperCreator(
      ObjectMapper objectMapper, JsonTypeWhiteListLoader jsonTypeWhiteListLoader) {
    log.trace("[TOOLKIT-JSON] Object Mapper Creator");
    return new ObjectMapperCreator(objectMapper, jsonTypeWhiteListLoader);
  }

  @Bean
  JacksonUtils jackson2Utils(ObjectMapperCreator objectMapperCreator) {
    log.trace("[TOOLKIT-JSON] Jackson2 Utils");
    JacksonUtils.instance.setObjectMapper(objectMapperCreator.getObjectMapper());
    return JacksonUtils.instance;
  }

  @Bean
  JsonTypeWhiteListLoader jsonTypeWhiteListLoader() {
    log.trace("[TOOLKIT-JSON] Json Type White List Loader");
    return new JsonTypeWhiteListLoader();
  }
}
