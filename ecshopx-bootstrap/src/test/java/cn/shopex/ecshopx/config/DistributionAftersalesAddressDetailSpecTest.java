package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorAftersalesAddressController;
import cn.shopex.ecshopx.distribution.service.DistributorAftersalesAddressReadService;
import cn.shopex.ecshopx.distribution.service.DistributorAftersalesAddressWriteService;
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

/** #586 获取店铺售后地址详情（GET）：live /v3/api-docs/admin 校验 AdminBearer、address_id path 参数（request hidden、无 requestBody）、成功 data 即地址行（23 固定键 + 8 条件 *_lang = 31）、200 oneOf 2（成功 + Dingo 422）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionAftersalesAddressDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionAftersalesAddressDetailSpecTest {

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
		DistributorAftersalesAddressController distributorAftersalesAddressController() {
			return new DistributorAftersalesAddressController(
					Mockito.mock(DistributorAftersalesAddressWriteService.class),
					Mockito.mock(DistributorAftersalesAddressReadService.class),
					new ObjectMapper(),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionAftersalesAddressDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/distributors/aftersalesaddress/{address_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.aftersales.address.detail", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺售后地址"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 address_id 一个 path 参数（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 address_id 一个 path 参数");
		assertEquals("address_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 即地址行（23 固定 + 8 条件 *_lang = 31）
		JsonNode data =
				schemas.path("DistributionAftersalesAddressDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("DistributionAftersalesAddressDetailRow"), "data 引用地址详情行");
		JsonNode rowProps = schemas.path("DistributionAftersalesAddressDetailRow").path("properties");
		assertEquals(31, rowProps.size(), "地址详情行恒 31 键（23 固定 + 8 条件 *_lang）");
		assertTrue(rowProps.has("address_id") && rowProps.has("logo") && rowProps.has("return_type"), "固定键");
		assertTrue(rowProps.has("name_lang") && rowProps.has("introduce_lang"), "条件 *_lang 键");

		// 200 oneOf 2：成功 + Dingo 业务失败（422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionAftersalesAddressDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}