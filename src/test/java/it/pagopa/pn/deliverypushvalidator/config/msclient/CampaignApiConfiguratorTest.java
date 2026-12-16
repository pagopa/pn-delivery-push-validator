package it.pagopa.pn.deliverypushvalidator.config.msclient;

import it.pagopa.pn.deliverypushvalidator.config.PnDeliveryPushValidatorConfigs;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.api.CampaignsApi;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CampaignApiConfiguratorTest {

    @Test
    void campaignsApiUsesConfiguredBaseUrl() {
        PnDeliveryPushValidatorConfigs cfg = Mockito.mock(PnDeliveryPushValidatorConfigs.class);
        Mockito.when(cfg.getCampaignBaseUrl()).thenReturn("http://localhost:8093");

        CampaignsApi api = new CampaignApiConfigurator().campaignsApi(new RestTemplate(), cfg);

        assertNotNull(api);
        assertEquals("http://localhost:8093", api.getApiClient().getBasePath());
    }
}
