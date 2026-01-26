package egovframework.domain.admin.dto;

import egovframework.domain.admin.enums.Role;

public record UserRoleResponse(Role role) {

    public static UserRoleResponse fromRole(Role role) {
        return new UserRoleResponse(role);
    }
}
