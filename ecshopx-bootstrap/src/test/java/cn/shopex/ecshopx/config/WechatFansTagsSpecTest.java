package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.WechatFansController;
import cn.shopex.ecshopx.members.service.WechatFansInfoService;
import cn.shopex.ecshopx.members.service.WechatFansListService;
import cn.shopex.ecshopx.members.service.WechatFansRemarkService;
import cn.shopex.ecshopx.members.service.WechatFansSyncService;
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

/** #879 用户标签列表（GET /wechat/fans/tags，空实现）：live /v3/api-docs/admin 校验 AdminBearer、无显式参数/requestBody、200 唯一 JSON 形态为 @Activated 失败信封（成功空 body）、401 仅 Dingo 形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = WechatFansTagsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFansTagsSpecTest {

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
		WechatFansController wechatFansController() {
			return new WechatFansController(
					Mockito.mock(WechatFansRemarkService.class),
					Mockito.mock(WechatFansInfoService.class),
					Mockito.mock(WechatFansListService.class),
					Mockito.mock(WechatFansSyncService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatFansTagsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wechat/fans/tags").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxFans.tags", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信粉丝"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式参数；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 200 唯一 JSON 形态：@Activated 失败信封（成功空 body，description 注明）
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("WechatFansTagsActivatedFailEnvelope"),
				"200 schema 为 Activated 失败信封");
		assertTrue(op.path("responses").path("200").path("description").asText().contains("空 body"),
				"200 description 注明成功空 body");

		// 401 仅 Dingo 形态
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无 401001 包装形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}