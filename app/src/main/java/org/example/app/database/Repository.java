package org.example.app.database;

// basic interface
// generic because we may want to process different data types
public interface Repository<T> {

    void save(T t);
}
