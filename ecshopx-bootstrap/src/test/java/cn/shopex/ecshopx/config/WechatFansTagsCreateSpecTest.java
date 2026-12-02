package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.dispatch.SyncWechatTagsDispatchPublisher;
import cn.shopex.ecshopx.members.api.admin.v1.WechatFansTagsController;
import cn.shopex.ecshopx.members.service.WechatFansTagsBatchSetService;
import cn.shopex.ecshopx.members.service.WechatFansTagsCreateService;
import cn.shopex.ecshopx.members.service.WechatFansTagsDeleteService;
import cn.shopex.ecshopx.members.service.WechatFansTagsListService;
import cn.shopex.ecshopx.members.service.WechatFansTagsUpdateService;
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

/** #881 微信标签创建（POST /wechat/tag）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（1 键 tag_name 必填；request/body hidden）、成功 data 2 键 tag_id/tag_name、200 oneOf 3（411/400/422 嵌入）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = WechatFansTagsCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFansTagsCreateSpecTest {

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
		WechatFansTagsController wechatFansTagsController() {
			return new WechatFansTagsController(
					Mockito.mock(WechatFansTagsCreateService.class),
					Mockito.mock(WechatFansTagsBatchSetService.class),
					Mockito.mock(WechatFansTagsUpdateService.class),
					Mockito.mock(WechatFansTagsDeleteService.class),
					Mockito.mock(SyncWechatTagsDispatchPublisher.class),
					Mockito.mock(WechatFansTagsListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatFansTagsCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wechat/tag").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("wxTags.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信标签"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody，1 键 tag_name 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("WechatFansTagsCreateBody"), "body 引用文档 schema");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("WechatFansTagsCreateBody");
		assertEquals(1, body.path("properties").size(), "body 恒 1 键");
		assertTrue(body.path("properties").has("tag_name"), "body 含 tag_name");
		assertTrue(body.path("required").toString().contains("tag_name"), "tag_name 必填");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 恒 2 键
		JsonNode data = schemas.path("WechatFansTagsCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("WechatFansTagsCreateData"), "data 引用创建结果");
		JsonNode result = schemas.path("WechatFansTagsCreateData");
		assertEquals(2, result.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", result.path("properties").path("tag_id").path("type").asText(), "tag_id 为数字");
		assertEquals("string", result.path("properties").path("tag_name").path("type").asText(), "tag_name 为字符串");

		// 200 oneOf 3：成功 + Dingo 业务失败（411/400/422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("WechatFansTagsCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("WechatFansTagsCreateActivatedFailEnvelope"));

		// 401 双形态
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
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400（嵌入 200）");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}