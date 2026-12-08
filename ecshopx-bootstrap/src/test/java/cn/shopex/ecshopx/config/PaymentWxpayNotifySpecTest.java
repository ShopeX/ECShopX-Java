package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.payment.api.open.WxpayNotifyController;
import cn.shopex.ecshopx.payment.service.WxpayNotifyFacade;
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
 * ECX-11429 微信支付异步通知（POST /wechatAuth/wxpay/notify）：live 默认 /v3/api-docs 校验
 * 公开回调（无分组 security）、四种 consumes 的 XML 请求体、恒 200 的 XML 应答与 FAIL 文案。
 */
@SpringBootTest(
		classes = PaymentWxpayNotifySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PaymentWxpayNotifySpecTest {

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
		WxpayNotifyController paymentOpenWxpayNotify() {
			return new WxpayNotifyController(Mockito.mock(WxpayNotifyFacade.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void paymentWxpayNotifyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/wechatAuth/wxpay/notify").path("post");
		assertFalse(op.isMissingNode(), "微信支付通知 POST operation 应存在于默认规格");
		assertEquals("wechatAuth.wxpay.notify", op.path("operationId").asText());
		assertEquals("微信支付异步通知", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("支付-微信支付回调"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0,
				"公开回调：默认规格不追加分组鉴权");
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").size() == 0,
				"无 query/path/header 入参");

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode());
		assertTrue(rb.path("required").asBoolean());
		assertEquals(
				Set.of("application/xml", "text/xml", "text/plain", "*/*"),
				fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("PaymentWxpayNotifyBody").path("properties");
		assertEquals(16, body.size(), "代码读取或参与验签的 16 个字段");
		assertTrue(body.has("appid") && body.has("sign") && body.has("attach"));
		assertTrue(body.path("attach").path("description").asText().contains("depositRecharge"));
		assertTrue(body.path("trade_type").path("description").asText().contains("APP"));

		JsonNode ack = schemas.path("PaymentWxpayNotifyAck").path("properties");
		assertEquals(Set.of("return_code", "return_msg"), fieldNames(ack));
		assertEquals(2, ack.path("return_code").path("enum").size());

		JsonNode ok = op.path("responses").path("200");
		assertEquals(Set.of("application/xml"), fieldNames(ok.path("content")));
		assertEquals(4, ok.path("content").path("application/xml").path("examples").size());
		assertEquals(1, op.path("responses").size(), "恒 200，无其它状态码");
		assertTrue(op.path("description").asText().contains("被吞掉仍回 SUCCESS"));
		assertTrue(op.path("description").asText().contains("禁用 DOCTYPE"));
		assertTrue(op.path("description").asText().contains("MD5"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		for (String group : new String[] {"front", "admin", "openapi"}) {
			String grouped =
					mockMvc
							.perform(get("/v3/api-docs/" + group))
							.andExpect(status().isOk())
							.andReturn()
							.getResponse()
							.getContentAsString();
			JsonNode g = new ObjectMapper().readTree(grouped);
			assertTrue(
					g.path("paths").path("/wechatAuth/wxpay/notify").isMissingNode(),
					"api.open 不属于 " + group + " 分组");
		}
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}