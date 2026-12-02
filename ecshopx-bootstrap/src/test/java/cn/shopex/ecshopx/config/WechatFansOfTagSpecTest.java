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

/** #884 标签下用户列表（GET /wechat/tag/fans）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（tag_id required，page/pageSize 可选）、无 requestBody、成功 data 2 键（行 18 键，tagids 字符串无富化）、200 oneOf 3（411 嵌入）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = WechatFansOfTagSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFansOfTagSpecTest {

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
	void wechatFansOfTagOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wechat/tag/fans").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxTags.fans", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信粉丝"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 query 参数：tag_id required，page/pageSize 可选（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "3 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			if ("tag_id".equals(name)) {
				assertTrue(p.path("required").asBoolean(), "tag_id required=true");
			} else {
				assertTrue(name.equals("page") || name.equals("pageSize"), "参数为 page/pageSize/tag_id");
				assertFalse(p.path("required").asBoolean(), "page/pageSize 可选");
			}
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键；行 18 键；tagids 字符串（无富化）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("WechatFansOfTagSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("WechatFansOfTagData"), "data 引用列表数据");
		JsonNode listData = schemas.path("WechatFansOfTagData");
		assertEquals(2, listData.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("WechatFansOfTagRow"), "list 元素引用行");
		JsonNode row = schemas.path("WechatFansOfTagRow");
		assertEquals(18, row.path("properties").size(), "行恒 18 键");
		assertEquals("string", row.path("properties").path("tagids").path("type").asText(), "tagids 为原始 CSV 字符串");
		assertFalse(row.path("properties").has("tags"), "无 tags 富化数组");

		// 200 oneOf 3：成功 + Dingo 业务失败（411）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("WechatFansOfTagSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("WechatFansOfTagActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}