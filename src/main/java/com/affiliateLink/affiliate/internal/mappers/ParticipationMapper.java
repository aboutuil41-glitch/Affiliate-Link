package com.affiliateLink.affiliate.internal.mappers;

import com.affiliateLink.affiliate.internal.dto.ParticipationResponse;
import com.affiliateLink.affiliate.internal.entities.Participation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParticipationMapper {

    @Mapping(target = "affiliateLink", expression = "java(\"/r/\" + participation.getCode())")
    ParticipationResponse toResponse(Participation participation);
}