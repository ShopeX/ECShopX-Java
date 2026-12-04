package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.AdminFixedTools;
import cn.shopex.ecshopx.mcp.tool.HttpToolDeclaration;
import cn.shopex.ecshopx.mcp.tool.LoopbackToolExecutor;
import cn.shopex.ecshopx.mcp.tool.ToolDeclarationRegistrar;
import cn.shopex.ecshopx.mcp.tool.catalog.MenuApiCatalog;
import cn.shopex.ecshopx.mcp.tool.catalog.MenuApiCatalogLoader;
import cn.shopex.ecshopx.mcp.tool.grant.MemberCouponGrantToolCallback;
import cn.shopex.ecshopx.mcp.tool.resolve.AdminApiCallToolCallback;
import cn.shopex.ecshopx.mcp.tool.resolve.MenuApisResolveToolCallback;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.tool.StaticToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import cn.shopex.ecshopx.mcp.auth.McpBearerAuthFilter;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpBearerRequiredFilter;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOptionalBearerFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableConfigurationProperties(McpProperties.class)
public class McpServerConfiguration {

	@Bean
	@ConditionalOnMissingBean
	UserAuthUrlBuilder userAuthUrlBuilder(McpProperties properties) {
		return new UserAuthUrlBuilder(properties);
	}

	@Bean
	@ConditionalOnMissingBean
	ApiLoopbackClient apiLoopbackClient(McpProperties properties, RestClient.Builder restClientBuilder) {
		return new ApiLoopbackClient(properties, restClientBuilder);
	}

	@Bean
	@ConditionalOnMissingBean
	LoopbackToolExecutor loopbackToolExecutor(ApiLoopbackClient apiLoopbackClient, ObjectMapper objectMapper) {
		return new LoopbackToolExecutor(apiLoopbackClient, objectMapper);
	}

	@Bean
	@ConditionalOnMissingBean
	MenuApiCatalog menuApiCatalog() {
		return MenuApiCatalogLoader.loadClasspath();
	}

	static List<ToolCallback> buildLoopbackToolCallbacks(
			LoopbackToolExecutor loopbackToolExecutor,
			ApiLoopbackClient apiLoopbackClient,
			MenuApiCatalog menuApiCatalog,
			McpProperties mcpProperties) {
		List<HttpToolDeclaration> declarations = new ArrayList<>(AdminFixedTools.allDeclarations());
		List<ToolCallback> callbacks = new ArrayList<>();
		for (HttpToolDeclaration declaration : declarations) {
			callbacks.add(ToolDeclarationRegistrar.toToolCallback(declaration, loopbackToolExecutor));
		}
		callbacks.add(new MemberCouponGrantToolCallback(loopbackToolExecutor, mcpProperties));
		callbacks.add(new MenuApisResolveToolCallback(menuApiCatalog, apiLoopbackClient));
		callbacks.add(new AdminApiCallToolCallback(menuApiCatalog, apiLoopbackClient));
		return callbacks;
	}

	@Bean
	ToolCallbackProvider mcpLoopbackToolCallbackProvider(
			LoopbackToolExecutor loopbackToolExecutor,
			ApiLoopbackClient apiLoopbackClient,
			MenuApiCatalog menuApiCatalog,
			McpProperties mcpProperties) {
		List<ToolCallback> callbacks = buildLoopbackToolCallbacks(
				loopbackToolExecutor, apiLoopbackClient, menuApiCatalog, mcpProperties);
		return new StaticToolCallbackProvider(callbacks.toArray(ToolCallback[]::new));
	}

	@Bean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	FilterRegistrationBean<McpBearerAuthFilter> mcpBearerAuthFilter(McpProperties mcpProperties) {
		FilterRegistrationBean<McpBearerAuthFilter> registration = new FilterRegistrationBean<>(
				new McpBearerAuthFilter(mcpProperties));
		String pattern = mcpProperties.getMcpPath();
		if (!pattern.startsWith("/")) {
			pattern = "/" + pattern;
		}
		registration.addUrlPatterns(pattern);
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 50);
		return registration;
	}

	@Bean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	FilterRegistrationBean<UserMcpBearerRequiredFilter> userMcpBearerRequiredFilter(McpProperties mcpProperties) {
		FilterRegistrationBean<UserMcpBearerRequiredFilter> registration = new FilterRegistrationBean<>(
				new UserMcpBearerRequiredFilter(mcpProperties));
		registration.addUrlPatterns(UserMcpPathSupport.oauthPath(mcpProperties));
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 51);
		return registration;
	}

	@Bean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	FilterRegistrationBean<UserMcpOptionalBearerFilter> userMcpOptionalBearerFilter(McpProperties mcpProperties) {
		FilterRegistrationBean<UserMcpOptionalBearerFilter> registration = new FilterRegistrationBean<>(
				new UserMcpOptionalBearerFilter(mcpProperties));
		registration.addUrlPatterns(UserMcpPathSupport.extPath(mcpProperties));
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 52);
		return registration;
	}
}