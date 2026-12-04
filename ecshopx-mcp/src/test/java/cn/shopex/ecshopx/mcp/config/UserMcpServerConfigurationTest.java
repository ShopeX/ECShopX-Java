package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.user.UserProbeTools;
import cn.shopex.ecshopx.mcp.tool.user.UserWhoamiAuthGate;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(classes = UserMcpServerConfigurationTest.TestContext.class)
@WebAppConfiguration
class UserMcpServerConfigurationTest {

	@Autowired
	@Qualifier("userMcpRouterFunction")
	private RouterFunction<ServerResponse> userMcpRouterFunction;

	@Autowired
	@Qualifier("userMcpExtRouterFunction")
	private RouterFunction<ServerResponse> userMcpExtRouterFunction;

	@Autowired
	@Qualifier("userMcpRuntime")
	private UserMcpRuntime userMcpRuntime;

	@Autowired
	@Qualifier("userMcpExtRuntime")
	private UserMcpRuntime userMcpExtRuntime;

	@Autowired
	private McpProperties mcpProperties;

	@Test
	void loadsSecondRouterBean() {
		assertNotNull(userMcpRouterFunction);
		assertNotNull(userMcpExtRouterFunction);
	}

	@Test
	void userMcpServerRegistersProbeAndOrderTools() {
		assertRegisteredTools(userMcpRuntime);
		assertRegisteredTools(userMcpExtRuntime);
	}

	@Test
	void whoamiSchemaOmitsUseExternalAuthorize() {
		ObjectMapper mapper = new ObjectMapper();
		UserWhoamiAuthGate gate = new UserWhoamiAuthGate(
				UserAuthMode.OAUTH_B,
				new UserAuthUrlBuilder(new McpProperties()),
				new ApiLoopbackClient(new McpProperties(), RestClient.builder()),
				mapper);
		String schema = whoamiInputSchema(UserProbeTools.callbacks(gate, mapper));
		assertFalse(schema.contains("use_external_authorize"));
		assertTrue(schema.contains("redirect"));
	}

	@Test
	void buildsDistinctEndpoints() {
		assertNotEquals(UserMcpPathSupport.oauthPath(mcpProperties), UserMcpPathSupport.extPath(mcpProperties));
	}

	private static void assertRegisteredTools(UserMcpRuntime runtime) {
		McpSyncServer userMcpSyncServer = runtime.server();
		Set<String> names = userMcpSyncServer.listTools().stream()
				.map(McpSchema.Tool::name)
				.collect(Collectors.toSet());
		assertEquals(
				Set.of(
						"mcp_user_whoami",
						"mcp_user_orders_list",
						"mcp_user_order_get",
						"mcp_user_order_logistics",
						"mcp_user_order_items_status",
						"mcp_user_member_benefits",
						"mcp_user_addresses_list",
						"mcp_user_promotions_list",
						"mcp_user_stores_nearby",
						"mcp_user_goods_recommend",
						"mcp_user_goods_search",
						"mcp_user_goods_get",
						"mcp_user_coupons_list",
						"mcp_user_points_get",
						"mcp_user_aftersales_list",
						"mcp_user_aftersales_get",
						"mcp_user_cart_get"),
				names);
	}

	private static String whoamiInputSchema(java.util.List<ToolCallback> callbacks) {
		return callbacks.stream()
				.map(ToolCallback::getToolDefinition)
				.filter(def -> UserProbeTools.WHOAMI_TOOL_NAME.equals(def.name()))
				.map(ToolDefinition::inputSchema)
				.findFirst()
				.orElseThrow();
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