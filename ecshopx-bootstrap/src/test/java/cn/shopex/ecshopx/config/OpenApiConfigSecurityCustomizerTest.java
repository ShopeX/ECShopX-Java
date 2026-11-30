package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;

class OpenApiConfigSecurityCustomizerTest {

	private static OperationCustomizer adminCustomizer() {
		GroupedOpenApi group = new OpenApiConfig().adminGroupedOpenApi();
		return group.getOperationCustomizers().iterator().next();
	}

	@Test
	@DisplayName("空 @SecurityRequirements 产生的不可变空 security 列表：不抛异常且保持公开端点 security: []")
	void immutableEmptySecurityFromEmptyAnnotationIsPreserved() {
		// springdoc OpenAPIService 对空 @SecurityRequirements 执行
		// operation.setSecurity(Collections.emptyList())，见 bspay/adapay CallBackController
		Operation operation = new Operation();
		operation.setSecurity(Collections.emptyList());

		Operation result = assertDoesNotThrow(() -> adminCustomizer().customize(operation, null));

		assertNotNull(result.getSecurity());
		assertTrue(result.getSecurity().isEmpty());
	}

	@Test
	@DisplayName("security 为 null 的普通 admin 接口：追加 AdminBearer")
	void nullSecurityGetsAdminBearer() {
		Operation operation = new Operation();

		Operation result = adminCustomizer().customize(operation, null);

		assertEquals(1, result.getSecurity().size());
		assertTrue(result.getSecurity().get(0).containsKey(OpenApiConfig.SCHEME_ADMIN_BEARER));
	}

	@Test
	@DisplayName("已有不可变非空 security 列表：复制后追加，不抛 UnsupportedOperationException")
	void immutableNonEmptySecurityIsCopiedBeforeAppend() {
		Operation operation = new Operation();
		operation.setSecurity(List.of(new SecurityRequirement().addList("Existing")));

		Operation result = assertDoesNotThrow(() -> adminCustomizer().customize(operation, null));

		assertEquals(2, result.getSecurity().size());
		assertTrue(result.getSecurity().get(0).containsKey("Existing"));
		assertTrue(result.getSecurity().get(1).containsKey(OpenApiConfig.SCHEME_ADMIN_BEARER));
	}

	@Test
	@DisplayName("front / openapi 分组同样兼容不可变空 security 列表")
	void otherGroupsTolerateImmutableEmptySecurity() {
		OpenApiConfig config = new OpenApiConfig();
		for (GroupedOpenApi group : List.of(config.frontGroupedOpenApi(), config.openapiGroupedOpenApi())) {
			Operation operation = new Operation();
			operation.setSecurity(Collections.emptyList());
			OperationCustomizer customizer = group.getOperationCustomizers().iterator().next();

			Operation result = assertDoesNotThrow(() -> customizer.customize(operation, null));

			assertTrue(result.getSecurity().isEmpty());
		}
	}
}
