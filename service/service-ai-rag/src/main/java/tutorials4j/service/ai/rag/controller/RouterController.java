package tutorials4j.service.ai.rag.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.service.ai.rag.router.GraphDatabaseService;
import tutorials4j.service.ai.rag.router.QueryRouteService;
import tutorials4j.service.ai.rag.router.RelationalDatabaseService;
import tutorials4j.service.ai.rag.router.VectorDatabaseService;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("router")
@RequiredArgsConstructor
public class RouterController {
  private final QueryRouteService queryRouteService;

  private final VectorDatabaseService vectorDatabaseService;

  private final GraphDatabaseService graphDatabaseService;

  private final RelationalDatabaseService relationalDatabaseService;

  @GetMapping("/route")
  public String route(String query) {
    return queryRouteService.route(query);
  }

  @RequestMapping("/query")
  public String ragQuery(HttpServletResponse response, @RequestParam String question) {
    response.setCharacterEncoding("UTF-8");

    String databaseType = queryRouteService.route(question);

    String result;
    switch (databaseType.trim()) {
      case "VECTOR":
        result = vectorDatabaseService.searchVectorDatabase(question);
        break;
      case "GRAPH":
        result = graphDatabaseService.searchGraphDatabase(question);
        break;
      case "RELATIONAL":
        result = relationalDatabaseService.searchRelationalDatabase(question);
        break;
      default:
        result = "无法确定合适的数据库类型，默认使用向量数据库: " + vectorDatabaseService.searchVectorDatabase(question);
    }

    return String.format("路由到: %s 数据库\n\n查询结果:\n%s", databaseType, result);
  }
}
