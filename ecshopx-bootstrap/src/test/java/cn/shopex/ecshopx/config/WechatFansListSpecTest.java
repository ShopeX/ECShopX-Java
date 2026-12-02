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

/** #876 微信用户列表（GET /wechat/fans/list）：live /v3/api-docs/admin 校验 AdminBearer、6 query 参数（均可选）、无 requestBody、成功 data 2 键（total_count/list 行 19 键，tags 3 键子行）、200 oneOf 2、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = WechatFansListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFansListSpecTest {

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
	void wechatFansListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wechat/fans/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxFans.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信粉丝"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 query 参数，均可选（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "6 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			names.add(p.path("name").asText());
		}
		for (String k : new String[] {"page", "pageSize", "nickname", "remark", "tag_id", "subscribed"}) {
			assertTrue(names.contains(k), "query 含 " + k);
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键；行 19 键；tags 3 键子行
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("WechatFansListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("WechatFansListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("WechatFansListData");
		assertEquals(2, listData.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("WechatFansListRow"), "list 元素引用行");
		JsonNode row = schemas.path("WechatFansListRow");
		assertEquals(19, row.path("properties").size(), "行恒 19 键");
		assertFalse(row.path("properties").has("tagids_csv"), "内部键 tagids_csv 不输出");
		JsonNode tags = row.path("properties").path("tags");
		assertEquals("array", tags.path("type").asText());
		assertTrue(tags.path("items").path("$ref").asText().contains("WechatFansListTagItem"), "tags 元素引用子行");
		JsonNode tagItem = schemas.path("WechatFansListTagItem");
		assertEquals(3, tagItem.path("properties").size(), "tags 子行 3 键");
		JsonNode tagids = row.path("properties").path("tagids");
		assertEquals("array", tagids.path("type").asText());
		assertEquals("string", tagids.path("items").path("type").asText(), "tagids 元素字符串");

		// 200 oneOf 2：成功 + @Activated 失败（无 422 路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("WechatFansListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("WechatFansListActivatedFailEnvelope"));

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