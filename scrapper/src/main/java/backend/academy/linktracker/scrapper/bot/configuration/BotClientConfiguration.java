package backend.academy.linktracker.scrapper.bot.configuration;

import backend.academy.linktracker.scrapper.bot.client.BotClient;
import backend.academy.linktracker.scrapper.properties.BotClientProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class BotClientConfiguration {

    @Bean
    public BotClient botClient(BotClientProperties props) {
        RestClient restClient = RestClient.builder().baseUrl(props.getBaseUrl()).build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(BotClient.class);
    }
}
