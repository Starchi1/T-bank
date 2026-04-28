package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.properties.ScrapperClientProperties;
import backend.academy.linktracker.bot.scrapper.client.ScrapperClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ScrapperClientConfiguration {

    @Bean
    public ScrapperClient scrapperClient(ScrapperClientProperties props) {
        RestClient restClient = RestClient.builder().baseUrl(props.getBaseUrl()).build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(ScrapperClient.class);
    }
}
