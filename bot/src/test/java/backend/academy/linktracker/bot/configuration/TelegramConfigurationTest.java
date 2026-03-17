package backend.academy.linktracker.bot.configuration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.GetMe;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(classes = TelegramConfigurationTest.TestConfig.class)
@EnableWireMock
@TestPropertySource(
        properties = {
            "app.telegram.token=test-token",
            "app.telegram.url=http://localhost:${wiremock.server.port}/bot",
            "app.telegram.update-listener-sleep=100ms",
            "app.telegram.debug=false"
        })
class TelegramConfigurationTest {

    @Autowired
    TelegramBot telegramBot;

    @Autowired
    TelegramProperties telegramProperties;

    @Test
    void telegramBotBeanCreatedAndUsesConfiguredUrl() {
        assertNotNull(telegramBot);
        assertNotNull(telegramProperties);

        stubFor(post(urlPathTemplate("/bot{token}/getMe"))
                .willReturn(aResponse().withStatus(200).withBody("""
                                {
                                  "ok": true,
                                  "result": {
                                    "id": 1,
                                    "is_bot": true,
                                    "first_name": "test-bot",
                                    "username": "test_bot"
                                  }
                                }
                                """)));

        telegramBot.execute(new GetMe());

        verify(postRequestedFor(urlPathTemplate("/bot{token}/getMe")).withPathParam("token", equalTo("test-token")));
    }

    @Configuration
    @EnableConfigurationProperties(TelegramProperties.class)
    @Import(TelegramConfiguration.class)
    static class TestConfig {}
}
