package tutorials4j.service.ai.rag.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.generate.SqlQueryService;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("generate")
@RequiredArgsConstructor
public class GenerateController {

  private final SqlQueryService sqlQueryService;

  @GetMapping("sql")
  public String sql(String query) {
    return sqlQueryService.text2sql(query);
  }
}
