package com.project.platform.mapper;

import org.springframework.stereotype.Component;

import com.project.platform.dto.GovernmentDepartmentResponse;
import com.project.platform.dto.GovernmentProblemResponse;
import com.project.platform.dto.StartupProductResponse;
import com.project.platform.dto.StartupResponse;
import com.project.platform.dto.UserResponse;
import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupProduct;
import com.project.platform.entity.User;

@Component
public class EntityMapper {

    public UserResponse toUserResponse(User user, String role) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                role
        );
    }

    public GovernmentDepartmentResponse toDepartmentResponse(
            GovernmentDepartment department) {

        return new GovernmentDepartmentResponse(
                department.getId(),
                department.getName(),
                department.getMinistry(),
                department.getLevel(),
                department.getState(),
                department.getContactEmail(),
                department.getContactPhone(),
                department.getDescription()
        );
    }

    public GovernmentProblemResponse toProblemResponse(
            GovernmentProblem problem) {

        return new GovernmentProblemResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getDomain(),
                problem.getBudgetMin(),
                problem.getBudgetMax(),
                problem.getDeadline(),
                problem.getStatus(),
                problem.getDepartment().getId()
        );
    }

    public StartupResponse toStartupResponse(Startup startup) {
        return new StartupResponse(
                startup.getId(),
                startup.getName(),
                startup.getRegistrationNumber(),
                startup.getDpiitNumber(),
                startup.getSector(),
                startup.getFoundedYear(),
                startup.getTeamSize(),
                startup.getCity(),
                startup.getState(),
                startup.getWebsite(),
                startup.getDescription()
        );
    }

    public StartupProductResponse toProductResponse(
            StartupProduct product) {

        return new StartupProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStage()
        );
    }
}