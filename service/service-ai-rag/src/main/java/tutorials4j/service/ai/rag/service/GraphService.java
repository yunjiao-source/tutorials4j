package tutorials4j.service.ai.rag.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tutorials4j.service.ai.rag.model.DirectorMoviesDto;
import tutorials4j.service.ai.rag.repository.MovieGraphRepository;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Service
@RequiredArgsConstructor
public class GraphService {
  private final MovieGraphRepository repository;

  public String retrieveContext(String movieName) {
    List<DirectorMoviesDto> results = repository.findOtherMoviesBySameDirector(movieName);

    if (results.isEmpty()) {
      return "未找到导演过《" + movieName + "》的导演的其他作品。";
    }

    StringBuilder sb = new StringBuilder();
    for (DirectorMoviesDto dto : results) {
      String director = dto.getDirector();
      List<String> movies = dto.getOtherMovies();
      sb.append(String.format("- 导演 %s 还执导了：%s\n", director, String.join("、", movies)));
    }
    return sb.toString().trim();
  }
}
