package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.wechat.api.open.WxappLegacyQrcodeController;
import cn.shopex.ecshopx.wechat.service.WxappLegacyQrcodePngService;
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
 * ECX-11429 获取小程序码 PNG（GET /wechatAuth/wxapp/qrcode.png，canonical）：live 默认 /v3/api-docs 校验
 * 8 个 query、image/png 二进制成功体，以及**无 @DingoResponse → 业务失败为真实 422 {code,msg}**。
 */
@SpringBootTest(
		classes = WechatOpenWxappQrcodeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatOpenWxappQrcodeSpecTest {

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
		WxappLegacyQrcodeController wxappLegacyQrcodeController() {
			return new WxappLegacyQrcodeController(Mockito.mock(WxappLegacyQrcodePngService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatOpenWxappQrcodeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/wechatAuth/wxapp/qrcode.png").path("get");
		assertFalse(op.isMissingNode(), "小程序码 canonical GET operation 应存在于默认规格");
		assertEquals("wechatAuth.wxapp.qrcode.png", op.path("operationId").asText());
		assertEquals("获取小程序码PNG", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("微信-小程序码"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		Set<String> required = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			query.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				required.add(p.path("name").asText());
			}
		}
		assertEquals(
				Set.of("company_id", "appid", "temp_name", "page", "id", "distributor_id", "dtid", "uid"),
				query);
		assertEquals(Set.of("company_id"), required);

		JsonNode ok = op.path("responses").path("200").path("content");
		assertEquals(Set.of("image/png"), fieldNames(ok));
		assertEquals("binary", ok.path("image/png").path("schema").path("format").asText());

		JsonNode fail = op.path("responses").path("422");
		assertFalse(fail.isMissingNode(), "无 @DingoResponse → 真实 422");
		JsonNode failContent = fail.path("content").path("application/json");
		assertTrue(
				failContent.path("schema").path("$ref").asText()
						.endsWith("WechatOpenWxappQrcodeFailEnvelope"));
		assertEquals(3, failContent.path("examples").size());
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode failProps = schemas.path("WechatOpenWxappQrcodeFailEnvelope").path("properties");
		assertEquals(Set.of("code", "msg"), fieldNames(failProps), "标准 ApiResult，非 Dingo 信封");
		assertEquals(7, failProps.path("msg").path("enum").size());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("canonical 路由"));
		assertTrue(op.path("description").asText().contains("distributor_id 改名 dtid"));
		assertTrue(op.path("description").asText().contains("写 Redis share_id 映射"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}