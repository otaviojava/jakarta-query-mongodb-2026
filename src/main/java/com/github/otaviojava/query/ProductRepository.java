package com.github.otaviojava.query;

import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.Repository;
import org.bson.types.ObjectId;

@Repository
public interface ProductRepository extends BasicRepository<Product, ObjectId> {
}
