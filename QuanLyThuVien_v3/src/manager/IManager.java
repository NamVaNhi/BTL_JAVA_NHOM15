package manager;

import java.util.List;

public interface IManager<T> {
    boolean add(T item);
    boolean edit(T item);
    boolean delete(String id);
    List<T> getAll();
}
