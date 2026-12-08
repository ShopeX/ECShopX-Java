package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.systemlink.OmsQueueLogWritePort;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.SaasErpInboundController;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpAcVerifier;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpActDispatcher;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpCompanyResolver;
import cn.shopex.ecshopx.thirdparty.service.saaserp.inbound.SaasErpInboundResponseWriter;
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
 * ECX-11429 SaaS ERP 入站网关（POST /api/thirdparty/saaserp）：live 默认 /v3/api-docs 校验
 * 双 mediaType 请求体、act 七枚举、text/html 与 application/json 双应答通道、
 * 500 空体，以及「过滤器未豁免本路径 → 真实 401」的实证结论。
 */
@SpringBootTest(
		classes = ThirdPartySaasErpInboundSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ThirdPartySaasErpInboundSpecTest {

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
		SaasErpInboundController saasErpInboundController() {
			return new SaasErpInboundController(
					Mockito.mock(SaasErpAcVerifier.class),
					Mockito.mock(SaasErpCompanyResolver.class),
					Mockito.mock(SaasErpActDispatcher.class),
					Mockito.mock(SaasErpInboundResponseWriter.class),
					Mockito.mock(OmsQueueLogWritePort.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void thirdPartySaasErpInboundOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/thirdparty/saaserp").path("post");
		assertFalse(op.isMissingNode(), "SaaS ERP 入站 POST operation 应存在于默认规格");
		assertEquals("thirdparty.saaserp.inbound", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("第三方-SaaS ERP入站"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				header.add(p.path("name").asText());
			} else {
				assertEquals("query", p.path("in").asText());
				query.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("act", "ac", "to_node_id"), query);
		assertEquals(Set.of("Authorization"), header);

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode());
		assertEquals(
				Set.of("application/json", "application/x-www-form-urlencoded"),
				fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("ThirdPartySaasErpInboundBody").path("properties");
		assertEquals(Set.of("ac", "act", "to_node_id"), fieldNames(body));
		assertEquals(7, body.path("act").path("enum").size(), "七个生产 act");

		JsonNode ack = schemas.path("ThirdPartySaasErpInboundAck").path("properties");
		assertEquals(
				Set.of("result", "code", "shopex_time", "msg", "info"), fieldNames(ack));
		assertEquals(2, ack.path("result").path("enum").size());
		assertEquals("integer", ack.path("code").path("type").asText());

		JsonNode ok = op.path("responses").path("200").path("content");
		assertEquals(Set.of("text/html", "application/json"), fieldNames(ok), "双 Content-Type 通道");
		assertEquals(3, ok.path("text/html").path("examples").size());
		assertEquals(1, ok.path("application/json").path("examples").size());

		JsonNode filter401 = schemas.path("ThirdPartyOperatorFilter401Data").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(filter401), "过滤器 401 无 code");
		assertFalse(op.path("responses").path("401").isMissingNode());
		JsonNode serverError = op.path("responses").path("500");
		assertFalse(serverError.isMissingNode());
		assertTrue(serverError.path("content").isMissingNode(), "500 为空响应体");

		assertTrue(op.path("description").asText().contains("未豁免"));
		assertTrue(op.path("description").asText().contains("拼字面量 \"Array\""));
		assertTrue(op.path("description").asText().contains("非字符串值"));
		assertTrue(op.path("description").asText().contains("query 优先"));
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