package ${{ values.javaPackage }}.todo.exception;

/** Thrown when a Todo with a given id cannot be found. */
public class TodoNotFoundException extends RuntimeException {

  private final Long id;

  public TodoNotFoundException(Long id) {
    super("Todo not found with id: " + id);
    this.id = id;
  }

  public Long getId() {
    return id;
  }
}
