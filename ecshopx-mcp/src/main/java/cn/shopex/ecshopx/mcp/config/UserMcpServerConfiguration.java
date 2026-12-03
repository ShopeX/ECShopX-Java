package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.user.UserProbeTools;
import cn.shopex.ecshopx.mcp.tool.user.UserWhoamiAuthGate;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.json.jackson.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.WebMvcStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;
import java.util.Objects;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class UserMcpServerConfiguration {

	@Bean
	@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
	static BeanDefinitionRegistryPostProcessor adminMcpTransportPrimaryMarker() {
		return new BeanDefinitionRegistryPostProcessor() {
			@Override
			public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {
				// no-op
			}

			@Override
			public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
				markPrimary(beanFactory, "webMvcStreamableServerTransportProvider");
			}
		};
	}

	@Bean
	UserWhoamiAuthGate userWhoamiAuthGate(
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			@Qualifier("objectMapper") ObjectMapper objectMapper) {
		return new UserWhoamiAuthGate(authUrlBuilder, loopbackClient, objectMapper);
	}

	@Bean(destroyMethod = "closeGracefully")
	WebMvcStreamableServerTransportProvider userMcpTransportProvider(
			@Qualifier("objectMapper") ObjectMapper objectMapper,
			McpProperties props) {
		String endpoint = props.getUser().getPath();
		if (!StringUtils.hasText(endpoint)) {
			endpoint = "/api/mcp-user";
		}
		if (!endpoint.startsWith("/")) {
			endpoint = "/" + endpoint;
		}
		return WebMvcStreamableServerTransportProvider.builder()
				.jsonMapper(new JacksonMcpJsonMapper(objectMapper))
				.mcpEndpoint(endpoint)
				.build();
	}

	@Bean
	McpSyncServer userMcpSyncServer(
			@Qualifier("userMcpTransportProvider") WebMvcStreamableServerTransportProvider userMcpTransportProvider,
			UserWhoamiAuthGate gate,
			@Qualifier("objectMapper") ObjectMapper objectMapper) {
		List<ToolCallback> tools = UserProbeTools.callbacks(gate, objectMapper);
		var specs = McpToolUtils.toSyncToolSpecification(tools);
		return McpServer.sync(userMcpTransportProvider)
				.serverInfo("ecshopx-user", "0.1.0")
				.capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
				.tools(specs)
				.build();
	}

	@Bean("userMcpRouterFunction")
	RouterFunction<ServerResponse> userMcpRouterFunction(
			@Qualifier("userMcpTransportProvider") WebMvcStreamableServerTransportProvider userMcpTransportProvider,
			@Qualifier("userMcpSyncServer") McpSyncServer userMcpSyncServer) {
		Objects.requireNonNull(userMcpSyncServer);
		return userMcpTransportProvider.getRouterFunction();
	}

	private static void markPrimary(ConfigurableListableBeanFactory registry, String beanName) {
		if (registry.containsBeanDefinition(beanName)) {
			BeanDefinition definition = registry.getBeanDefinition(beanName);
			definition.setPrimary(true);
		}
	}
}