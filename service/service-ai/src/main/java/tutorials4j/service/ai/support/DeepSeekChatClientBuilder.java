package tutorials4j.service.ai.support;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatModel;

/**
 * TODO
 *
 * @author Yun Jiao
 */
public class DeepSeekChatClientBuilder extends AbstractChatClientBuilder {
  private final DeepSeekChatModel deepSeekChatModel;

  public DeepSeekChatClientBuilder(
      ChatClientBuilderCreater chatClientBuilderCreater, DeepSeekChatModel deepSeekChatModel) {
    super(chatClientBuilderCreater);
    this.deepSeekChatModel = deepSeekChatModel;
  }

  @Override
  public ChatModel getChatModel() {
    return deepSeekChatModel;
  }

  @Override
  public ModelType getModelType() {
    return ModelType.deepseek;
  }
}
