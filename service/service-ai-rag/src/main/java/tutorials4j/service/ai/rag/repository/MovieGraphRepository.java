package tutorials4j.service.ai.rag.repository;

import java.util.List;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import tutorials4j.service.ai.rag.model.DirectorMoviesDto;
import tutorials4j.service.ai.rag.model.Movie;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Repository
public interface MovieGraphRepository extends Neo4jRepository<Movie, String> {
  @Query(
      """
            MATCH (m:Movie {title: $title}) <-[:DIRECTED]- (d:Director) -[:DIRECTED]-> (other:Movie)
            WHERE other.title <> $title
            RETURN d.name AS director, collect(other.title + ' (' + other.year + ')') AS otherMovies
            """)
  List<DirectorMoviesDto> findOtherMoviesBySameDirector(String title);
}
