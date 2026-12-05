package tutorials4j.service.ai.support;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.springframework.ai.chat.model.ChatModel;

/**
 * TODO
 *
 * @author Yun Jiao
 */
public class DashScopeChatClientBuilder extends AbstractChatClientBuilder {
  private final DashScopeChatModel dashScopeChatModel;

  public DashScopeChatClientBuilder(
      ChatClientBuilderCreater chatClientBuilderCreater, DashScopeChatModel dashScopeChatModel) {
    super(chatClientBuilderCreater);
    this.dashScopeChatModel = dashScopeChatModel;
  }

  @Override
  public ChatModel getChatModel() {
    return dashScopeChatModel;
  }

  @Override
  public ModelType getModelType() {
    return ModelType.dashscope;
  }
}
