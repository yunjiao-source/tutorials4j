package tutorials4j.service.ai.config;

import cn.dev33.satoken.same.SaSameUtil;
import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import io.modelcontextprotocol.common.McpTransportContext;
import java.net.URI;
import java.net.http.HttpRequest.Builder;
import org.springframework.stereotype.Component;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.util.SecurityUtils;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Component
public class SaTokenMcpSyncHttpClientRequestCustomizer
    implements McpSyncHttpClientRequestCustomizer {

  @Override
  public void customize(
      Builder builder, String method, URI endpoint, String body, McpTransportContext context) {
    builder
        .header(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken())
        .header(DefaultConsts.HTTP_HEADER_LOGIN_ID, SecurityUtils.getAccountEmptyIfNull());
  }
}
