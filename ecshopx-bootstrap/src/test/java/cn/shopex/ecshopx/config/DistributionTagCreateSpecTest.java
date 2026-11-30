package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorTagsController;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsCreateService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsDelInputNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorTagsDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsGetInfoService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsListRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelInputNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelWriteService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsUpdateService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

/** #574 添加店铺标签：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（5 键，4 必填，@FlexibleBody hidden）、成功 data 10 键行、200 oneOf 3（成功 + Dingo 业务失败 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionTagCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionTagCreateSpecTest {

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
		DistributorTagsController distributorTagsController() {
			return new DistributorTagsController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DistributorMenuPermissionService.class),
					Mockito.mock(DistributorTagsCreateService.class),
					Mockito.mock(DistributorTagsDeleteService.class),
					Mockito.mock(DistributorTagsUpdateService.class),
					Mockito.mock(DistributorTagsListRequestGate.class),
					Mockito.mock(DistributorTagsListCoreService.class),
					Mockito.mock(DistributorTagsGetInfoService.class),
					Mockito.mock(DistributorTagsRelWriteService.class),
					Mockito.mock(DistributorTagsRelRequestGate.class),
					Mockito.mock(DistributorTagsRelInputNormalizer.class),
					Mockito.mock(DistributorTagsDelInputNormalizer.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper(),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionTagCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/tag").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("distribution.tag.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺标签"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body hidden → 无可见 parameters；操作级 requestBody 存在
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无可见参数");
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionTagCreateBody");
		assertEquals(5, body.path("properties").size(), "请求体恒 5 键");
		assertTrue(body.path("properties").has("tag_name"));
		assertTrue(body.path("properties").has("front_show"));
		assertTrue(body.path("properties").has("description"));
		JsonNode required = body.path("required");
		assertTrue(required.toString().contains("tag_name"), "tag_name 必填");
		assertTrue(required.toString().contains("tag_color"), "tag_color 必填");
		assertTrue(required.toString().contains("font_color"), "font_color 必填");
		assertTrue(required.toString().contains("front_show"), "front_show 必填");

		// 成功 data 10 键行（复用 DistributionTagListRow）
		JsonNode createData =
				schemas.path("DistributionTagCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(createData.path("$ref").asText().contains("DistributionTagListRow"), "data 应引用标签行");
		assertEquals(10, schemas.path("DistributionTagListRow").path("properties").size(), "标签行恒 10 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionTagCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionTagCreateActivatedFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装（unauthorized=true）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}