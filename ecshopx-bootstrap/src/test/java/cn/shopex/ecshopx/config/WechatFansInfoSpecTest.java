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

/** #875 微信用户基本信息（GET /wechat/fans）：live /v3/api-docs/admin 校验 AdminBearer、类级 Tag、query open_id 唯一显式参数（可选）、无 requestBody、成功 data 18 键行或空形态 data=[]、200 oneOf 3、401 仅 Dingo 形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = WechatFansInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFansInfoSpecTest {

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
	void wechatFansInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wechat/fans").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxFans.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信粉丝"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：query open_id（可选）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 query open_id 一个显式参数");
		JsonNode openId = params.get(0);
		assertEquals("open_id", openId.path("name").asText());
		assertEquals("query", openId.path("in").asText());
		assertFalse(openId.path("required").asBoolean(), "open_id 可选");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 18 键行；空形态 data 数组
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("WechatFansInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("WechatFansInfoRow"), "data 引用粉丝行");
		JsonNode row = schemas.path("WechatFansInfoRow");
		assertEquals(18, row.path("properties").size(), "行恒 18 键");
		for (String k : new String[] {
			"company_id", "authorizer_appid", "subscribed", "open_id", "nickname", "sex", "city", "country",
			"province", "language", "headimgurl", "subscribe_time", "unionid", "remark", "groupid", "tagids",
			"tagpop", "remarkpop"
		}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}
		JsonNode emptyData = schemas.path("WechatFansInfoEmptyEnvelope").path("properties").path("data");
		assertEquals("array", emptyData.path("type").asText(), "空形态 data 为数组");

		// 200 oneOf 3：成功行 + 空形态 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("WechatFansInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("WechatFansInfoEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("WechatFansInfoActivatedFailEnvelope"));

		// 401 仅 Dingo 形态（方法内无 UnauthorizedException 路径）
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