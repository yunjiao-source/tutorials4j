package tutorials4j.service.ai.rag.controller;

import com.alibaba.cloud.ai.transformer.splitter.RecursiveCharacterTextSplitter;
import com.alibaba.cloud.ai.transformer.splitter.SentenceSplitter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.reader.DocumentReaderFactory;
import tutorials4j.service.ai.rag.splitter.MarkdownHeaderTextSplitter;
import tutorials4j.service.ai.rag.splitter.WordHeaderTextSplitter;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("text-splitter")
@RequiredArgsConstructor
public class TextSplitterController {
  private final DocumentReaderFactory factory;

  @GetMapping("token-text-splitter")
  public List<Document> tokenTextSplitter(@RequestParam("path") String path) {
    Resource res = new ClassPathResource("RAG材料\\Java工程师成神之路.pdf");
    try {
      // 加载文档
      List<Document> documents = factory.read(res.getFile());

      documents = cleanDocuments(documents);

      // 文档分片
      documents = tokenTextSplitter(documents);

      return documents;
    } catch (IOException e) {
      throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
    }
  }

  @GetMapping("recursive-character-text-splitter")
  public List<Document> recursiveCharacterTextSplitter() {
    Resource res = new ClassPathResource("RAG材料\\Java工程师成神之路.pdf");
    try {
      // 加载文档
      List<Document> documents = factory.read(res.getFile());

      documents = cleanDocuments(documents);

      documents = recursiveCharacterTextSplitter(documents);

      return documents;
    } catch (IOException e) {
      throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
    }
  }

  @GetMapping("sentence-splitter")
  public List<Document> sentenceSplitter(@RequestParam("path") String path) {
    Resource res = new ClassPathResource("RAG材料\\Java工程师成神之路.pdf");
    try {
      // 加载文档
      List<Document> documents = factory.read(res.getFile());

      documents = cleanDocuments(documents);

      documents = sentenceSplitter(documents);

      return documents;
    } catch (IOException e) {
      throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
    }
  }

  @GetMapping("markdown-header-text-splitter")
  public List<Document> markdownHeaderTextSplitter() {
    Resource res = new ClassPathResource("RAG材料\\父子分片.md");
    try {
      // 加载文档
      List<Document> documents = factory.read(res.getFile());

      documents = markdownHeaderTextSplitter(documents);

      return documents;
    } catch (IOException e) {
      throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
    }
  }

  @GetMapping("word-header-text-splitter")
  public List<Document> wordHeaderTextSplitter() {
    Resource res = new ClassPathResource("RAG材料\\员工考勤休假管理标准.docx");
    try {
      // 加载文档
      List<Document> documents = factory.read(res.getFile());

      documents = wordHeaderTextSplitter(documents);

      return documents;
    } catch (IOException e) {
      throw new RuntimeException("读取文件失败: " + e.getMessage(), e);
    }
  }

  /** 文本清洗 */
  public List<Document> cleanDocuments(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return documents;
    }

    return documents.stream()
        .map(
            doc -> {
              if (doc == null || doc.getText() == null) {
                return doc;
              }

              String text = doc.getText();

              // 1. 去掉多余空白字符（空格、制表符、换行等）
              text = text.replaceAll("\\s+", " ").trim();

              // 2. 去掉无意义的乱码或特殊符号
              text = text.replaceAll("[^\\p{L}\\p{N}\\p{P}\\p{Z}\\n]", "");

              // 3. 可选：统一大小写
              // text = text.toLowerCase();

              // 4. 按换行拆分段落，去除重复段落
              String[] paragraphs = text.split("\\n+");
              Set<String> seen = new LinkedHashSet<>();
              for (String para : paragraphs) {
                String trimmed = para.trim();
                if (!trimmed.isEmpty()) {
                  seen.add(trimmed);
                }
              }

              text = String.join("\n", seen);
              return new Document(text);
            })
        .collect(Collectors.toList());
  }

  /** 进行 Token 感知切分 */
  public List<Document> tokenTextSplitter(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return Collections.emptyList();
    }

    TokenTextSplitter splitter =
        TokenTextSplitter.builder()
            .withChunkSize(800)
            .withMinChunkSizeChars(350)
            .withChunkOverlap(100) // 增加块间重叠，提升连贯性
            .withKeepSeparator(true)
            .withMinChunkLengthToEmbed(10)
            .withMaxNumChunks(5000)
            .withPunctuationMarks(List.of('。', '？', '！', '；', '\n')) // 关键：加入中文标点
            .build();

    return splitter.apply(documents);
  }

  /** 递归字符切分 */
  public List<Document> recursiveCharacterTextSplitter(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return Collections.emptyList();
    }

    RecursiveCharacterTextSplitter splitter = new RecursiveCharacterTextSplitter();

    return splitter.apply(documents);
  }

  // 基于 OpenNLP 的句子感知切分
  public List<Document> sentenceSplitter(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return Collections.emptyList();
    }

    SentenceSplitter splitter = new SentenceSplitter();

    return splitter.apply(documents);
  }

  public List<Document> markdownHeaderTextSplitter(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return Collections.emptyList();
    }

    MarkdownHeaderTextSplitter splitter =
        new MarkdownHeaderTextSplitter(
            Map.of("#", "一级标题", "##", "二级标题", "###", "三基标题"), false, false, true);

    return splitter.apply(documents);
  }

  public List<Document> wordHeaderTextSplitter(List<Document> documents) {
    if (CollectionUtils.isEmpty(documents)) {
      return Collections.emptyList();
    }

    WordHeaderTextSplitter splitter =
        new WordHeaderTextSplitter(
            Arrays.asList(1, 2, 3),
            false,
            false,
            false, // 启用父子关系
            1000,
            100);

    return splitter.apply(documents);
  }
}
