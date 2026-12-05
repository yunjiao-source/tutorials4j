package tutorials4j.service.ai.rag.reader;

import java.io.File;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Component
@RequiredArgsConstructor
public class DocumentReaderFactory {
  private final List<DocumentReaderStrategy> strategies;

  public List<Document> read(File file) throws IOException {
    for (DocumentReaderStrategy strategy : strategies) {
      if (strategy.supports(file)) {
        return strategy.read(file);
      }
    }
    throw new IllegalArgumentException("不支持的文件类型: " + file.getName());
  }
}
