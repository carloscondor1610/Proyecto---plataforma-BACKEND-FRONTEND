package com.company.project.mapper;

import com.company.project.domain.User;
import com.company.project.dto.UserProfileResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    UserProfileResponse toProfileResponse(User user);
}