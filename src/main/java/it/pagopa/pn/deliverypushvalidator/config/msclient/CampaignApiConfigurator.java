package it.pagopa.pn.deliverypushvalidator.config.msclient;

import it.pagopa.pn.deliverypushvalidator.config.PnDeliveryPushValidatorConfigs;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.ApiClient;
import it.pagopa.pn.deliverypushvalidator.generated.openapi.msclient.campaign.api.CampaignsApi;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

@Configuration
public class CampaignApiConfigurator {
    @Bean
    @Primary
    public CampaignsApi campaignsApi(@Qualifier("withTracing") RestTemplate restTemplate, PnDeliveryPushValidatorConfigs cfg){
        ApiClient newApiClient = new ApiClient(restTemplate);
        newApiClient.setBasePath(cfg.getCampaignBaseUrl());
        return new CampaignsApi( newApiClient );
    }
}
