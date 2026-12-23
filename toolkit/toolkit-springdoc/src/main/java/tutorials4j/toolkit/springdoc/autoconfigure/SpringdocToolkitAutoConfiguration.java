package tutorials4j.toolkit.springdoc.autoconfigure;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Springdoc 工具包自动装配，提供默认的 OpenAPI 文档描述与外部文档信息。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
public class SpringdocToolkitAutoConfiguration implements WebMvcConfigurer {
  /** 当前应用名称，用于拼接接口文档描述。 */
  @Value("${spring.application.name:}")
  private String name;

  /** 输出 Springdoc 工具包自动装配的跟踪日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-SPRINGDOC] Springdoc Toolkit Auto Configuration");
  }

  /**
   * 创建默认的 OpenAPI 文档定义，用户自定义 OpenAPI Bean 时不注册。
   *
   * @return OpenAPI 文档定义
   */
  @Bean
  @ConditionalOnMissingBean
  OpenAPI toolkitOpenAPI() {
    log.trace("[TOOLKIT-SPRINGDOC] Toolkit Open API");
    return new OpenAPI()
        .info(
            new Info()
                .title("接口文档")
                .version("Swagger V3")
                .description(name + "的应用服务文档")
                .license(new License().name("MIT License").url("https://mit-license.org/")))
        .externalDocs(
            new ExternalDocumentation()
                .description("Tutorials For Java")
                .url("https://gitee.com/yunjiao-source/tutorials4j"));
  }
}
