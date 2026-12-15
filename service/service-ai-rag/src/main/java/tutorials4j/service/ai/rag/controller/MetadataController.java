package tutorials4j.service.ai.rag.controller;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.embedding.EmbeddingService;
import tutorials4j.service.ai.rag.reader.DocumentReaderFactory;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("metadata")
@RequiredArgsConstructor
public class MetadataController implements InitializingBean {
  private final EmbeddingService embeddingService;
  private final DocumentReaderFactory factory;
  private final PgVectorStore vectorStore;
  private final ChatModel chatModel;

  private ChatClient chatClient;

  @GetMapping("/retrieve")
  public String retrieveMetadata(String query, String fileName) {
    SearchRequest searchRequest =
        SearchRequest.builder()
            .query(query)
            .filterExpression("fileName == '" + fileName + "'")
            .build();

    return embeddingService.similaritySearch(searchRequest).toString();
  }

  @GetMapping("/retrieve-advisor")
  public String retrieveAdvisorWithMetadata(String query, String fileName) {
    return chatClient
        .prompt(query)
        .advisors(
            advisorSpec ->
                advisorSpec.param("qa_filter_expression", "fileName == '" + fileName + "'"))
        .call()
        .content();
  }

  @Override
  public void afterPropertiesSet() throws Exception {

    // 自定义Prompt模板
    PromptTemplate promptTemplate =
        new PromptTemplate(
            """
                请基于以下提供的参考文档内容，回答用户的问题。
                如果参考文档中没有相关信息，请直接说明"没有找到相关信息"，不要编造内容。

                参考文档内容:
                {question_answer_context}

                用户问题: {query}
                """);

    QuestionAnswerAdvisor questionAnswerAdvisor =
        QuestionAnswerAdvisor.builder(vectorStore)
            .searchRequest(SearchRequest.builder().similarityThreshold(0.5).topK(5).build())
            .promptTemplate(promptTemplate)
            .build();

    this.chatClient =
        ChatClient.builder(chatModel)
            // 实现 Logger 的 Advisor
            .defaultAdvisors(questionAnswerAdvisor)
            // 设置 ChatClient 中 ChatModel 的 Options 参数
            .defaultOptions(DashScopeChatOptions.builder().topP(0.7))
            .build();
  }
}
