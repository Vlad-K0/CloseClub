package com.vladko.closeclub.mapper;

import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.entity.UserAccessKey;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface UserAccessKeyMapper {

    @Mapping(source = "id", target = "qrcode")
    @Mapping(source = "isActive", target = "active")
    QRCodeResponseDTO toDto(UserAccessKey key);

    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "key.qrcode", target = "newQrUuid")
    CheckInResponseDTO toCheckInDto(User user, QRCodeResponseDTO key);
}