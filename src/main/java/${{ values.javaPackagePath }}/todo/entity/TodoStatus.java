package ${{ values.javaPackage }}.todo.entity;

/** Lifecycle status of a {@link Todo} item. */
public enum TodoStatus {
  OPEN,
  IN_PROGRESS,
  DONE,
  CANCELLED
}
