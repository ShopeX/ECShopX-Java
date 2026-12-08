package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.shuyun.api.callback.v1.ShuyunOpenPlatformLoyaltyGradeCallbackController;
import cn.shopex.ecshopx.shuyun.auth.InboundSignedCallbackPreparer;
import cn.shopex.ecshopx.shuyun.service.openplatform.LoyaltyGradeCallbackService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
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

/**
 * ECX-11429 数云会员等级变更回调（POST /api/v1/shuyun/open-platform/callback/loyalty-grade）：
 * live 默认 /v3/api-docs 校验签名参数（query + header）、JSON body 6 键、恒 200 的三键字符串信封。
 */
@SpringBootTest(
		classes = ShuyunLoyaltyGradeCallbackSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShuyunLoyaltyGradeCallbackSpecTest {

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
		ShuyunOpenPlatformLoyaltyGradeCallbackController shuyunOpenPlatformLoyaltyGradeCallbackV1() {
			return new ShuyunOpenPlatformLoyaltyGradeCallbackController(
					Mockito.mock(InboundSignedCallbackPreparer.class),
					Mockito.mock(LoyaltyGradeCallbackService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shuyunLoyaltyGradeCallbackOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/shuyun/open-platform/callback/loyalty-grade").path("post");
		assertFalse(op.isMissingNode(), "等级变更回调 POST operation 应存在于默认规格");
		assertTrue(
				op.path("operationId").asText().startsWith("shuyun.open-platform.callback.loyalty-grade"),
				"双路径同方法：springdoc 会给其中一个 operationId 追加序号后缀");
		assertEquals("数云会员等级变更回调", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("数云-开放平台回调"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "签名可走 query 或 header，二者均非强制");
			if ("query".equals(p.path("in").asText())) {
				query.add(p.path("name").asText());
			} else if ("header".equals(p.path("in").asText())) {
				header.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("appId", "sign", "callBackTime"), query);
		assertEquals(Set.of("SY-Request-Sign", "SY-Request-Time"), header);

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode());
		assertTrue(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("appId", "platCode", "limitShops", "id", "grade", "gradeId"),
				fieldNames(schemas.path("ShuyunLoyaltyGradeCallbackBody").path("properties")));
		assertTrue(schemas.path("ShuyunLoyaltyGradeCallbackBody").path("properties")
				.path("gradeId").path("description").asText().contains("仅 grade 缺失"));

		JsonNode ack = schemas.path("ShuyunLoyaltyGradeCallbackAck").path("properties");
		assertEquals(Set.of("msg", "code", "success"), fieldNames(ack));
		assertEquals("string", ack.path("code").path("type").asText());
		assertEquals("string", ack.path("success").path("type").asText());
		assertEquals(11, ack.path("code").path("enum").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(ok.path("schema").path("$ref").asText().endsWith("ShuyunLoyaltyGradeCallbackAck"));
		assertEquals(4, ok.path("examples").size());
		assertEquals(1, op.path("responses").size(), "恒 200，无其它状态码");
		assertTrue(op.path("description").asText().contains("raw body 默认参与签名"));
		assertTrue(op.path("description").asText().contains("等级未变化直接返回成功"));
		assertTrue(op.path("description").asText().contains("双路径等价"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 别名路径（2079）由同一方法承载，契约逐面一致
		JsonNode alias =
				root.path("paths").path("/api/v1/third/shuyun/open-platform/callback/loyalty-grade").path("post");
		assertFalse(alias.isMissingNode(), "third 别名路径应同样出现在规格中");
		assertEquals(op.path("summary").asText(), alias.path("summary").asText());
		assertEquals(op.path("description").asText(), alias.path("description").asText());
		assertEquals(op.path("tags").toString(), alias.path("tags").toString());
		assertEquals(op.path("parameters").toString(), alias.path("parameters").toString(), "签名参数一致");
		assertEquals(
				op.path("requestBody").path("content").path("application/json").path("schema").toString(),
				alias.path("requestBody").path("content").path("application/json").path("schema").toString(),
				"请求体 schema 一致");
		assertEquals(
				op.path("responses").toString(), alias.path("responses").toString(), "应答契约一致");
		String baseId = "shuyun.open-platform.callback.loyalty-grade";
		Set<String> ids = Set.of(op.path("operationId").asText(), alias.path("operationId").asText());
		assertEquals(Set.of(baseId, baseId + "_1"), ids, "同方法两路径：其中一个 operationId 带 _1 后缀");
		assertFalse(alias.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}