package com.library.dto;

import com.library.entity.Permission;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;

/**
 * Data Transfer Object for Permission entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Permission information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDTO {

    @ApiModelProperty(value = "Unique identifier")
    private Long id;

    @ApiModelProperty(value = "Permission name", required = true, example = "BOOK_CREATE")
    @NotBlank(message = "Permission name is required")
    @Size(min = 2, max = 100)
    private String name;

    @ApiModelProperty(value = "Display name", example = "Create Books")
    private String displayName;

    @ApiModelProperty(value = "Permission description")
    private String description;

    @ApiModelProperty(value = "Resource this permission applies to", example = "BOOK")
    private String resource;

    @ApiModelProperty(value = "Action type")
    private Permission.PermissionAction action;

    @ApiModelProperty(value = "Category for grouping permissions")
    private String category;

    @ApiModelProperty(value = "Whether this is a system permission")
    private Boolean isSystem;

    @ApiModelProperty(value = "Number of roles with this permission")
    private Integer roleCount;
}
