package com.malotocs.part2.repository;

import com.malotocs.part2.domain.entity.Problem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemRepository extends MongoRepository<Problem, String> {
    Problem findTopByOrderByCreatedAtDesc();
    List<Problem> findAllByOrderByCreatedAtDesc();

}
