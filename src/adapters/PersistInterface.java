package adapters;

import domain.EntityInterface;

import java.util.ArrayList;
import java.util.UUID;

public interface PersistInterface<T extends EntityInterface> {
    void save(T entity);

    void delete(T entity);

    ArrayList<T> listAll();

    T findOneById(UUID id);
}