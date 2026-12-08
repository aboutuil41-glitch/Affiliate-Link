package com.affiliateLink.affiliate.internal.mappers;

import com.affiliateLink.affiliate.internal.dto.ConversionResponse;
import com.affiliateLink.affiliate.internal.entities.Conversion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConversionMapper {
    ConversionResponse toResponse(Conversion conversion);
}