package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.kujiale.api.admin.v1.KuController;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksBindItemService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksItemsListService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksListService;
import cn.shopex.ecshopx.kujiale.service.KujialeDesignerWorksUnbindItemService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** #828 解绑设计师作品与商品（DELETE /kujiale/designer-works/unbind-item，DINGO_FIXED，无 @Activated）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody oneOf 2（单对象 2 键均必填 / 对象数组 items 引用）、成功外层 data → inner 6 键（errors 可选）、200 oneOf 2、400 plain、401 双形态（Dingo + plain）、403、500、无真实 422。 */
@SpringBootTest(
		classes = KujialeUnbindItemSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class KujialeUnbindItemSpecTest {

	@Configuration
	@EnableAutoConfiguration(
			exclude = {
				DataSourceAutoConfiguration.class,
				DataSourceTransactionManagerAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class,
				SecurityAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class
			})
	@Import(OpenApiConfig.class)
	static class MiniConfig {
		@Bean
		KuController kuController() {
			return new KuController(
					Mockito.mock(KujialeDesignerWorksBindItemService.class),
					Mockito.mock(KujialeDesignerWorksUnbindItemService.class),
					Mockito.mock(KujialeDesignerWorksItemsListService.class),
					Mockito.mock(KujialeDesignerWorksListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void kujialeUnbindItemOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/kujiale/designer-works/unbind-item").path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals("kujiale.designer-works.unbind-item", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-酷家乐"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无 parameters；DELETE 有操作级 requestBody oneOf 2
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "DELETE 应有 requestBody");
		assertTrue(reqBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodyOneOf =
				reqBody.path("content").path("application/json").path("schema").path("oneOf");
		assertEquals(2, bodyOneOf.size(), "body oneOf 恒 2 形态（单对象/对象数组）");
		assertTrue(bodyOneOf.toString().contains("KujialeUnbindItemBinding"));
		assertTrue(bodyOneOf.toString().contains("KujialeUnbindItemBindingsArray"));

		JsonNode schemas = root.path("components").path("schemas");
		// 单行入参 2 键均必填
		JsonNode binding = schemas.path("KujialeUnbindItemBinding");
		assertEquals(2, binding.path("properties").size(), "单行入参恒 2 键");
		Set<String> required = new HashSet<>();
		binding.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(Set.of("design_id", "item_id"), required, "design_id/item_id 均必填");
		// 数组形态 items 引用单行
		JsonNode arr = schemas.path("KujialeUnbindItemBindingsArray");
		assertEquals("array", arr.path("type").asText());
		assertTrue(arr.path("items").path("$ref").asText().contains("KujialeUnbindItemBinding"), "数组元素引用单行入参");

		// 成功外层 {data:inner}；inner 6 键（errors 可选）
		JsonNode success = schemas.path("KujialeUnbindItemSuccess");
		assertEquals(1, success.path("properties").size(), "成功外层仅 data 键");
		assertTrue(success.path("properties").path("data").path("$ref").asText().contains("KujialeUnbindItemInner"));
		JsonNode inner = schemas.path("KujialeUnbindItemInner");
		assertEquals(6, inner.path("properties").size(), "inner 恒 6 键（含可选 errors）");
		assertTrue(inner.path("properties").has("success") && inner.path("properties").has("message")
				&& inner.path("properties").has("total") && inner.path("properties").has("success_count")
				&& inner.path("properties").has("fail_count") && inner.path("properties").has("errors"));
		assertEquals("boolean", inner.path("properties").path("success").path("type").asText());

		// 200 oneOf 2：成功 + DINGO_FIXED 业务失败（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("KujialeUnbindItemSuccess"));
		assertTrue(oneOf200.toString().contains("KujialeUnbindItemBizFailEnvelope"));
		JsonNode bizData = schemas.path("KujialeUnbindItemBizFailData");
		assertEquals(2, bizData.path("properties").size(), "业务失败 data 2 键（无 code/errors）");

		// 400 plain（空体）
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("KujialeBindItemBadRequestPlain"), "400 为 plain 信封");

		// 401 双形态：Dingo + plain
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("KujialeBindItemUnauthorizedPlain"));

		// 403 拦截器 + 500；无真实 422（嵌入 200）
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}