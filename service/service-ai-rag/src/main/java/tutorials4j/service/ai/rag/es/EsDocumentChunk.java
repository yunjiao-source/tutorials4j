package tutorials4j.service.ai.rag.es;

import java.util.Map;
import lombok.Data;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Data
public class EsDocumentChunk {

  private String id;
  private String content;
  private Map<String, Object> metadata;
}
