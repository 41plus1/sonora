package com.sonora.dao;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {
    void save(T entity);
    void delete(int id);
    void update(T entity);
    Optional<T> findById(int id);
    List<T> findAll();
    List<Integer> findAllIds();

}
