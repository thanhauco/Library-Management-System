package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for Role entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Role information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO {

    @ApiModelProperty(value = "Unique identifier")
    private Long id;

    @ApiModelProperty(value = "Role name", required = true, example = "ROLE_MEMBER")
    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50)
    @Pattern(regexp = "^ROLE_[A-Z_]+$")
    private String name;

    @ApiModelProperty(value = "Display name", example = "Library Member")
    private String displayName;

    @ApiModelProperty(value = "Role description")
    private String description;

    @ApiModelProperty(value = "Whether this is the default role for new users")
    private Boolean isDefault;

    @ApiModelProperty(value = "Hierarchy level for role ordering")
    private Integer hierarchyLevel;

    @ApiModelProperty(value = "Permission names assigned to this role")
    @Builder.Default
    private Set<String> permissions = new HashSet<>();

    @ApiModelProperty(value = "Number of users with this role")
    private Integer userCount;

    public String getSimpleName() {
        if (name != null && name.startsWith("ROLE_")) {
            return name.substring(5);
        }
        return name;
    }
}
