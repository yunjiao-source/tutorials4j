package tutorials4j.service.ai.rag.model;

import java.util.List;
import lombok.Data;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Data
public class DirectorMoviesDto {
  private String director;
  private List<String> otherMovies;

  public DirectorMoviesDto() {}

  public DirectorMoviesDto(String director, List<String> otherMovies) {
    this.director = director;
    this.otherMovies = otherMovies;
  }
}
