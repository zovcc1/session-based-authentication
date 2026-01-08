package com.app.authentication.session.mapper;

import com.app.authentication.session.dto.UserLoginResponse;
import com.app.authentication.session.dto.UserRegisterDto;
import com.app.authentication.session.model.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserMapper {
    UserMapper userMapper = Mappers.getMapper(UserMapper.class);


    User toEntity(UserRegisterDto userRegisterDto);

    List<User> toEntity1(List<UserRegisterDto> userRegisterDto);

    UserRegisterDto toDto(User user);

    List<UserRegisterDto> toDto(List<User> user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    User partialUpdate(UserRegisterDto userRegisterDto, @MappingTarget User user);

    User toEntity(UserLoginResponse userLoginResponse);

    List<User> toEntity(List<UserLoginResponse> userLoginResponse);

    UserLoginResponse toDto1(User user);

    List<UserLoginResponse> toDto1(List<User> user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    User partialUpdate(UserLoginResponse userLoginResponse, @MappingTarget User user);
}
