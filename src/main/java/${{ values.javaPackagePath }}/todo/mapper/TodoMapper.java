package ${{ values.javaPackage }}.todo.mapper;

import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper between {@link Todo} entity and DTOs.
 *
 * <p>Configured with {@code componentModel = "spring"} via the compiler argument in {@code
 * pom.xml}. MapStruct generates the implementation at compile-time; no hand-written mapping code is
 * required.
 */
@Mapper
public interface TodoMapper {

  /**
   * Maps a {@link CreateTodoRequest} to a new {@link Todo} entity.
   *
   * <p>The initial status is always {@link TodoStatus#OPEN}; id, version, and audit timestamps are
   * managed by JPA.
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "status", constant = "OPEN")
  @Mapping(target = "completed", constant = "false")
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Todo toEntity(CreateTodoRequest request);

  /** Maps a {@link Todo} entity to a {@link TodoResponse} DTO. */
  TodoResponse toResponse(Todo todo);

  /**
   * Applies non-null fields from {@code request} to an existing {@code todo} entity.
   *
   * <p>Null values in the request are ignored (patch semantics). Audit and identity fields are
   * always ignored.
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void updateEntityFromRequest(
      ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest request, @MappingTarget Todo todo);
}
