package com.brightideas.controller;

import com.brightideas.dto.TopicResponse;
import com.brightideas.service.TopicService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    /** Frontend getTopics(). */
    @GetMapping("/api/topics")
    public List<TopicResponse> topics() {
        return topicService.list();
    }
}
