package com.affiliateLink.affiliate.internal.mappers;

import com.affiliateLink.affiliate.internal.dto.CommissionResponse;
import com.affiliateLink.affiliate.internal.entities.Commission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CommissionMapper {
    CommissionResponse toResponse(Commission commission);
}