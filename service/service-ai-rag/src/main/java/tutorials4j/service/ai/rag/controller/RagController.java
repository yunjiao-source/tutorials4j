package tutorials4j.service.ai.rag.controller;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.reader.DocumentReaderFactory;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("rag")
@RequiredArgsConstructor
public class RagController {
  private final DocumentReaderFactory factory;

  @GetMapping("read")
  public List<Document> readDocument(@RequestParam("path") String path) {
    File file = new File(path);
    if (!file.exists() || !file.isFile()) {
      throw new IllegalArgumentException("文件不存在或不是有效文件: " + path);
    }
    try {
      List<Document> documents = factory.read(file);

      return cleanDocuments(documents);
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
}
