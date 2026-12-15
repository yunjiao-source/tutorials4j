package tutorials4j.service.ai.rag.controller;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.cleaner.DocumentCleaner;
import tutorials4j.service.ai.rag.embedding.EmbeddingService;
import tutorials4j.service.ai.rag.reader.DocumentReaderFactory;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("embedding")
@RequiredArgsConstructor
public class EmbeddingController {
  private final EmbeddingService embeddingService;
  private final EmbeddingModel embeddingModel;
  private final DocumentReaderFactory factory;

  @GetMapping("/test")
  public String test() {
    for (float i : embeddingModel.embed("test")) {
      System.out.println(i);
    }
    return "success";
  }

  @GetMapping("embed")
  public String embed(String fileName) {
    Resource res = new ClassPathResource("files\\" + fileName);
    List<Document> documents;
    try {
      documents = factory.read(res.getFile());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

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
    List<Document> allChunkedDocuments =
        DocumentCleaner.cleanDocuments(documents).stream()
            .flatMap(document -> splitter.split(document).stream())
            .collect(Collectors.toList());

    // 向量化并存储
    embeddingService.embedAndStore(DocumentCleaner.cleanDocuments(allChunkedDocuments));

    return "success";
  }
}
