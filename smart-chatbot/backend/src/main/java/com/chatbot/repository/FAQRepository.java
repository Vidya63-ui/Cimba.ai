package com.chatbot.repository;

import com.chatbot.model.FAQ;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FAQRepository extends MongoRepository<FAQ, String> {

    List<FAQ> findByQuestionContainingIgnoreCaseOrAnswerContainingIgnoreCase(
            String question,
            String answer
    );

    List<FAQ> findByCategory(String category);

    @Query("{ $or: [ " +
           "{ 'question': { $regex: ?0, $options: 'i' } }, " +
           "{ 'answer': { $regex: ?0, $options: 'i' } }, " +
           "{ 'category': { $regex: ?0, $options: 'i' } } " +
           "] }")
    List<FAQ> searchByKeyword(String keyword);
}
