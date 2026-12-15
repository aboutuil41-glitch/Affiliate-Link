package com.affiliateLink.affiliate.internal.repositories;

import com.affiliateLink.affiliate.internal.entities.Commission;

import java.math.BigDecimal;

public interface StatProjections {
    interface ClickStat { Long getOwnerId(); Long getTotal(); Long getBillable(); }
    interface CountStat { Long getOwnerId(); Long getTotal(); }
    interface AmountStat { Long getOwnerId(); Commission.Status getStatus(); BigDecimal getTotal(); }
}