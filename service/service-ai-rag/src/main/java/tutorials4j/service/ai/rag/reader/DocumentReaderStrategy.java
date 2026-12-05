package tutorials4j.service.ai.rag.reader;

import java.io.File;
import java.io.IOException;
import java.util.List;
import org.springframework.ai.document.Document;

/**
 * TODO
 *
 * @author Yun Jiao
 */
public interface DocumentReaderStrategy {
  /** 判断是否支持该文件 */
  boolean supports(File file);

  /** 读取文件并返回 Document 列表 */
  List<Document> read(File file) throws IOException;
}
