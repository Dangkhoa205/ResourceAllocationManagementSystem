package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.ProjectRequest;
import com.khoahd19.ram.dto.ProjectResponse;
import com.khoahd19.ram.entity.Project;
import com.khoahd19.ram.exception.DuplicateCodeException;
import com.khoahd19.ram.exception.ProjectNotFoundException;
import com.khoahd19.ram.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ProjectResponse create(ProjectRequest request) {
        if (projectRepository.existsByProjectCode(request.projectCode())) {
            throw new DuplicateCodeException("Project code already exists: " + request.projectCode());
        }
        Project project = new Project(request.projectCode(), request.projectName(),
                request.customer(), request.startDate(), request.endDate(), request.status());
        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll().stream().map(ProjectResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        return projectRepository.findById(id)
                .map(ProjectResponse::from)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }
}
