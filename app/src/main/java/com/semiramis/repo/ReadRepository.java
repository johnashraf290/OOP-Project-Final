package com.semiramis.repo;

import java.util.ArrayList;

/**
 * Generic interface: T is the kind of object the repository reads (Employee, Product, ...).
 * Every repository below extends it with its own type, so findAll() always returns the right list.
 */
public interface ReadRepository<T> {
    ArrayList<T> findAll();
}
