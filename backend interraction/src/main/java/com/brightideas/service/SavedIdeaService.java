package com.brightideas.service;

import com.brightideas.dto.IdeaResponse;
import com.brightideas.entity.SavedIdea;
import com.brightideas.repository.SavedIdeaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** "Saved & favourites". Saving and unsaving are idempotent. */
@Service
public class SavedIdeaService {

    private final IdeaService ideaService;
    private final SavedIdeaRepository savedIdeaRepository;

    public SavedIdeaService(IdeaService ideaService, SavedIdeaRepository savedIdeaRepository) {
        this.ideaService = ideaService;
        this.savedIdeaRepository = savedIdeaRepository;
    }

    public void save(String userId, String ideaId) {
        ideaService.findOrThrow(ideaId);
        if (!savedIdeaRepository.existsByUserIdAndIdeaId(userId, ideaId)) {
            SavedIdea saved = new SavedIdea();
            saved.setUserId(userId);
            saved.setIdeaId(ideaId);
            savedIdeaRepository.save(saved);
        }
    }

    public void unsave(String userId, String ideaId) {
        savedIdeaRepository.deleteByUserIdAndIdeaId(userId, ideaId);
    }

    /** Saved ideas, most recently saved first. */
    public List<IdeaResponse> list(String userId) {
        List<String> ids = savedIdeaRepository.findByUserIdOrderBySavedAtDesc(userId).stream()
                .map(SavedIdea::getIdeaId)
                .toList();
        return ideaService.getByIds(ids, userId);
    }
}
