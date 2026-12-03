package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringJUnitConfig(classes = UserMcpServerConfigurationTest.TestContext.class)
@WebAppConfiguration
class UserMcpServerConfigurationTest {

	@Autowired
	@Qualifier("userMcpRouterFunction")
	private RouterFunction<ServerResponse> userMcpRouterFunction;

	@Autowired
	private UserMcpRuntime userMcpRuntime;

	@Test
	void loadsSecondRouterBean() {
		assertNotNull(userMcpRouterFunction);
	}

	@Test
	void userMcpServerRegistersProbeToolsOnly() {
		McpSyncServer userMcpSyncServer = userMcpRuntime.server();
		Set<String> names = userMcpSyncServer.listTools().stream()
				.map(McpSchema.Tool::name)
				.collect(Collectors.toSet());
		assertEquals(Set.of("mcp_user_ping", "mcp_user_whoami"), names);
	}

	@Configuration
	@Import({ UserMcpServerConfiguration.class, McpServerConfiguration.class })
	@EnableConfigurationProperties(McpProperties.class)
	static class TestContext {

		@Bean
		ObjectMapper objectMapper() {
			return new ObjectMapper();
		}

		@Bean
		RestClient.Builder restClientBuilder() {
			return RestClient.builder();
		}
	}
}