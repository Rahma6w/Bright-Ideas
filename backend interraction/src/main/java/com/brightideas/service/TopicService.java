package com.brightideas.service;

import com.brightideas.dto.TopicResponse;
import com.brightideas.entity.Category;
import java.util.List;
import org.springframework.stereotype.Service;

/** Editorial "Around the workshop" topics. Each opens a feed category. */
@Service
public class TopicService {

    private static final List<TopicResponse> TOPICS = List.of(
            new TopicResponse("tech", "Tech & tomorrow", Category.TECH),
            new TopicResponse("design", "Everyday design", Category.ART),
            new TopicResponse("learning", "Learning together", Category.EDUCATION),
            new TopicResponse("creative", "Creative corners", Category.MUSIC));

    public List<TopicResponse> list() {
        return TOPICS;
    }
}
