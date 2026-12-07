package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.wsugc.api.front.v1.SettingController;
import cn.shopex.ecshopx.wsugc.service.setting.UgcSettingListReadService;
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

/**
 * ECX-11429 pullfeed（GET /api/v1/h5app/wxapp/mps/pullfeed）：live /v3/api-docs/front 校验
 * **空实现占位端点** —— 无入参、无响应体、security=[]（类级 @FrontNoAuth）。
 */
@SpringBootTest(
		classes = WsugcFrontPullfeedSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontPullfeedSpecTest {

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
		SettingController wsugcFrontV1Setting() {
			return new SettingController(Mockito.mock(UgcSettingListReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontPullfeedOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/mps/pullfeed").path("get");
		assertFalse(op.isMissingNode(), "pullfeed GET operation 应存在");
		assertEquals("h5app.wxapp.mps.pullfeed", op.path("operationId").asText());
		assertEquals("pullfeed", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC设置"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").size() == 0, "无入参");

		JsonNode ok = op.path("responses").path("200");
		assertFalse(ok.isMissingNode());
		assertTrue(ok.path("content").isMissingNode(), "空实现无响应体");
		assertEquals(1, op.path("responses").size(), "占位端点只有 200");
		assertTrue(op.path("description").asText().contains("空实现占位端点"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}