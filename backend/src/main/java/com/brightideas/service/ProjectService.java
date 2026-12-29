package com.brightideas.service;

/* Bright Ideas — Service métier (ProjectService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.ProjectRequest;
import com.brightideas.dto.ProjectResponse;
import com.brightideas.entity.Project;
import com.brightideas.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
/** Définition de class ProjectService. */
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    public ProjectService(ProjectRepository projectRepository, UserService userService) { this.projectRepository = projectRepository; this.userService = userService; }

    /** Méthode list : exécute cette opération métier. */
    public List<ProjectResponse> list(String userId) {
        userService.getUser(userId);
        return projectRepository.findByUserIdOrderByCreatedAtAsc(userId).stream().map(ProjectResponse::from).toList();
    }
    /** Méthode create : exécute cette opération métier. */
    public ProjectResponse create(ProjectRequest request, String userId) {
        userService.getActiveUser(userId);
        Project project = new Project(request.title().trim(), request.description().trim(), request.type(), MediaUrls.optionalImage(request.imageUrl()),
            request.fieldNotesLabel(), request.fileInfo(), userId);
        return ProjectResponse.from(projectRepository.save(project));
    }
    /** Méthode delete : exécute cette opération métier. */
    public void delete(String projectId, String userId) {
        userService.getActiveUser(userId);
        Project project = projectRepository.findByProjectIdAndUserId(projectId, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found or you do not own it."));
        projectRepository.delete(project);
    }
}
