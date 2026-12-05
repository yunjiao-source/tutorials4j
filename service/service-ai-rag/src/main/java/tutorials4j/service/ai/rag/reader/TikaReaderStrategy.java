package tutorials4j.service.ai.rag.reader;

import java.io.File;
import java.io.IOException;
import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Component
public class TikaReaderStrategy implements DocumentReaderStrategy {
  @Override
  public boolean supports(File file) {

    String name = file.getName().toLowerCase();
    return name.endsWith(".doc") || name.endsWith(".docx");
  }

  @Override
  public List<Document> read(File file) throws IOException {
    Resource resource = new FileSystemResource(file);
    return new TikaDocumentReader(resource).get();
  }
}
