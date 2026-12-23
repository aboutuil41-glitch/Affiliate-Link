package com.affiliateLink;

import com.affiliateLink.affiliate.internal.dto.PostbackRequest;
import com.affiliateLink.affiliate.internal.entities.Conversion;
import com.affiliateLink.affiliate.internal.services.ConversionService;
import com.affiliateLink.common.exception.ResourceNotFoundException;
import com.affiliateLink.profile.ProfileApi;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
class PostbackMetricsTest extends AbstractMySqlIT {

    @Autowired ConversionService service;
    @Autowired MeterRegistry meters;
    @MockitoBean ProfileApi profileApi;

    @Test
    void refusedPostbackIsTimedWithItsReason() {
        when(profileApi.isActive(1L)).thenReturn(true);
        PostbackRequest request = new PostbackRequest("unknown", "order-1", Conversion.Type.SALE, null);

        assertThatThrownBy(() -> service.declare(request, "1"))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThat(meters.get("affiliate.postbacks")
                .tags("resultat", "refuse", "raison", "CLIC_INCONNU").timer().count()).isEqualTo(1);
    }
}
