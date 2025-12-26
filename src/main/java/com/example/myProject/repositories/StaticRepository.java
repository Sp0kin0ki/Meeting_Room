package com.example.myProject.repositories;

import org.springframework.stereotype.Repository;

import com.example.myProject.entity.StaticValues;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface StaticRepository extends JpaRepository<StaticValues, String> {
    Optional<StaticValues> findByKey(String key);
}
