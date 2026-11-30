package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.adapay.api.admin.v1.CorpMemberController;
import cn.shopex.ecshopx.adapay.service.AdapayCorpMemberCreateService;
import cn.shopex.ecshopx.adapay.service.AdapayCorpMemberModifyService;
import cn.shopex.ecshopx.adapay.service.AdapayCorpMemberReadService;
import cn.shopex.ecshopx.adapay.service.AdapayCorpMemberUpdateService;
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

/** 最小 springdoc 上下文（开启 api-docs）：实跑 /v3/api-docs/admin，检查 #150 create 的 requestBody。 */
@SpringBootTest(
		classes = CorpMemberCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class CorpMemberCreateSpecTest {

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
		CorpMemberController corpMemberController() {
			return new CorpMemberController(
					Mockito.mock(AdapayCorpMemberCreateService.class),
					Mockito.mock(AdapayCorpMemberModifyService.class),
					Mockito.mock(AdapayCorpMemberUpdateService.class),
					Mockito.mock(AdapayCorpMemberReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void printCreateOperation() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/adapay/corp_member/create").path("post");
		JsonNode rb = op.path("requestBody");
		System.out.println("=== #150 requestBody mediaTypes ===");
		JsonNode content = rb.path("content");
		content.fieldNames().forEachRemaining(mt -> {
			JsonNode media = content.path(mt);
			System.out.println("  mediaType=" + mt);
			System.out.println("    schema=" + media.path("schema").toString());
			System.out.println("    example=" + media.path("example").toString());
			System.out.println("    examples=" + media.path("examples").toString());
		});
		System.out.println("=== #150 parameters ===");
		System.out.println(op.path("parameters").toString());
		System.out.println("=== #150 components schema names ===");
		root.path("components").path("schemas").fieldNames().forEachRemaining(n -> {
			if (n.contains("CorpMemberCreate")) System.out.println("  " + n);
		});

		// 回归断言：multipart 全量 schema 生效，无杂散 application/json part
		assertTrue(content.has("multipart/form-data"), "requestBody 应为 multipart/form-data");
		assertFalse(content.has("application/json"), "不应残留 application/json part 对象");
		assertEquals(
				"#/components/schemas/AdapayCorpMemberCreateBody",
				content.path("multipart/form-data").path("schema").path("$ref").asText());
		JsonNode body = root.path("components").path("schemas").path("AdapayCorpMemberCreateBody").path("properties");
		assertTrue(body.has("name") && body.has("card_name") && body.has("submit_review"), "18 字段应在 schema");
		assertTrue(body.has("attach_file") && body.has("confirm_letter_file"), "2 个文件 part 应在 schema");
		assertEquals("binary", body.path("attach_file").path("format").asText());

		// security 与鉴权面一致：类级 @AdminAuth + Operator JWT = admin 分组默认 AdminBearer，
		// 不属于「真实鉴权≠分组默认」场景，不应有空 @SecurityRequirements 覆盖
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "security 应为分组默认单条");
		assertTrue(security.get(0).has("AdminBearer"), "应沿用 AdminBearer，而非 security:[] 覆盖");
	}
}