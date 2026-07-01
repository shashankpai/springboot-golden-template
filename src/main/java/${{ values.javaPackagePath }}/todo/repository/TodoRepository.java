package ${{ values.javaPackage }}.todo.repository;

import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Todo} entities.
 *
 * <p>Custom queries use JPQL to remain database-agnostic. Named parameters are used throughout to
 * avoid positional parameter fragility.
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

  /** Returns a page of todos filtered by completion flag. */
  Page<Todo> findByCompleted(boolean completed, Pageable pageable);

  /** Returns a page of todos filtered by status. */
  Page<Todo> findByStatus(TodoStatus status, Pageable pageable);

  /**
   * Full-text search across title and description with optional status filtering.
   *
   * @param query search term (case-insensitive, partial match)
   * @param status optional status filter; pass {@code null} to ignore
   * @param completed optional completed filter; pass {@code null} to ignore
   * @param pageable pagination and sort
   */
  @Query(
      """
      SELECT t FROM Todo t
      WHERE (:query IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%'))
             OR LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:status IS NULL OR t.status = :status)
        AND (:completed IS NULL OR t.completed = :completed)
      """)
  Page<Todo> search(
      @Param("query") String query,
      @Param("status") TodoStatus status,
      @Param("completed") Boolean completed,
      Pageable pageable);

  /** Counts todos by completion status; used by health/metrics endpoints. */
  long countByCompleted(boolean completed);
}
