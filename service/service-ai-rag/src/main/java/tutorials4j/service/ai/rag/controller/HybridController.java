package tutorials4j.service.ai.rag.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.cleaner.DocumentCleaner;
import tutorials4j.service.ai.rag.embedding.EmbeddingService;
import tutorials4j.service.ai.rag.es.ElasticSearchService;
import tutorials4j.service.ai.rag.es.EsDocumentChunk;
import tutorials4j.service.ai.rag.reader.DocumentReaderFactory;
import tutorials4j.service.ai.rag.rerank.RerankUtil;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("hybrid")
@RequiredArgsConstructor
public class HybridController {
  private final EmbeddingService embeddingService;

  private final DocumentReaderFactory factory;

  private final ElasticSearchService elasticSearchService;

  @GetMapping("write")
  public String write(String fileName) throws Exception {
    Resource res = new ClassPathResource("files\\" + fileName);

    // 1. 加载文档
    List<Document> documents = factory.read(res.getFile());

    // 3. 文档分片
    TokenTextSplitter splitter =
        TokenTextSplitter.builder()
            .withChunkSize(1000)
            .withMinChunkSizeChars(350)
            .withChunkOverlap(50) // 增加块间重叠，提升连贯性
            .withKeepSeparator(true)
            .withMinChunkLengthToEmbed(10)
            .withMaxNumChunks(5000)
            .withPunctuationMarks(List.of('。', '？', '！', '；', '\n')) // 关键：加入中文标点
            .build();

    // 清洗并分段
    List<Document> spllittedDocuments =
        DocumentCleaner.cleanDocuments(documents).stream()
            .flatMap(document -> splitter.split(document).stream())
            .collect(Collectors.toList());

    List<Document> allChunkedDocuments = DocumentCleaner.cleanDocuments(spllittedDocuments);

    for (Document doc : allChunkedDocuments) {
      System.out.println(doc.getText());
      System.out.println(doc.getMetadata());
      System.out.println("--------------------------------------------------");
    }

    // 存储到ES
    List<EsDocumentChunk> esDocs =
        allChunkedDocuments.stream()
            .map(
                doc -> {
                  EsDocumentChunk es = new EsDocumentChunk();
                  es.setId(doc.getId());
                  es.setContent(doc.getText());
                  es.setMetadata(doc.getMetadata());
                  return es;
                })
            .toList();

    elasticSearchService.bulkIndex(esDocs);

    // 向量化并存储
    embeddingService.embedAndStore(allChunkedDocuments);

    return "success";
  }

  @GetMapping("searchFromEs")
  public List<EsDocumentChunk> searchFromEs(String keyword) throws Exception {
    return elasticSearchService.searchByKeyword(keyword);
  }

  @GetMapping("searchFromVector")
  public List<Document> searchFromVector(String keyword) throws Exception {
    return embeddingService.similaritySearch(keyword);
  }

  @GetMapping("searchFromHybrid")
  public List<String> searchFromHybrid(String keyword) throws Exception {
    List<EsDocumentChunk> esDocs = elasticSearchService.searchByKeyword(keyword);

    System.out.println(esDocs);
    System.out.println("================");

    List<Document> vectorDocs = embeddingService.similaritySearch(keyword);
    System.out.println(vectorDocs);
    System.out.println("================");

    List<String> result = RerankUtil.rerankFusion(vectorDocs, esDocs, keyword, 5);
    System.out.println(result);
    System.out.println("================");
    return result;
  }

  private final ChatModel chatModel;

  @GetMapping("chatToHybrid")
  public String chatToHybrid(String keyword) throws Exception {

    String newQuestion =
        chatModel.call(
            """
                你是一个问题改写大师，请改写用户的问题，使其更具体、更详细。
                如果其中有错别字，请你直接做修改。
                用户问题：

                """
                + keyword);

    System.out.println(newQuestion);

    List<EsDocumentChunk> esDocs = elasticSearchService.searchByKeyword(newQuestion);

    List<Document> vectorDocs = embeddingService.similaritySearch(newQuestion);

    List<String> result = RerankUtil.rerankFusion(vectorDocs, esDocs, newQuestion, 5);

    String prompt =
        """
                请根据以下文档内容，回答用户的问题。
                注意，你只能参考文档内容回答，不要自己做推理。
                文档内容：
                {contents}

                用户问题:
                {question}
                """;

    return chatModel
        .call(
            new PromptTemplate(prompt).create(Map.of("contents", result, "question", newQuestion)))
        .getResult()
        .getOutput()
        .getText();
  }
}
