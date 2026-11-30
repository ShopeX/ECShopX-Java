package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.DeliveryStaffDataController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.deliverystaff.AdminDeliveryStaffDataExportParamBuilder;
import cn.shopex.ecshopx.datacube.service.deliverystaff.AdminDeliveryStaffDataListService;
import cn.shopex.ecshopx.datacube.service.deliverystaff.DeliveryStaffDataExportFacadeService;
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

/** #502 获取配送员统计列表：live /v3/api-docs/admin 校验 AdminBearer、12 query（year Integer 余 String）、Dingo 仅 data 信封（行恒 34 键 + role_data 8 键）、200 oneOf 4、400 双形态、401 双形态。 */
@SpringBootTest(
		classes = DeliveryStaffDataSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DeliveryStaffDataSpecTest {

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
		DeliveryStaffDataController deliveryStaffDataController() {
			return new DeliveryStaffDataController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(AdminDeliveryStaffDataExportParamBuilder.class),
					Mockito.mock(DeliveryStaffDataExportFacadeService.class),
					Mockito.mock(AdminDeliveryStaffDataListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void deliveryStaffDataOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/deliverystaffdata").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("datacube.deliverystaff.data", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方配送员统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 12 个 query 参数，均可选；year 为 integer，其余 string
		JsonNode params = op.path("parameters");
		assertEquals(12, params.size(), "应有 12 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
			String expectedType = "year".equals(p.path("name").asText()) ? "integer" : "string";
			assertEquals(expectedType, p.path("schema").path("type").asText(),
					p.path("name").asText() + " 类型");
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功 Dingo 信封仅 data 键；data 恒 2 键；行恒 34 键；角色行 8 键
		JsonNode envelope = schemas.path("DatacubeDeliveryStaffDataSuccessEnvelope");
		assertEquals(1, envelope.path("properties").size(), "Dingo 信封仅 data 键");
		JsonNode dataProps = schemas.path("DatacubeDeliveryStaffDataData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count") && dataProps.has("list"));
		JsonNode row = schemas.path("DatacubeDeliveryStaffDataRow").path("properties");
		assertEquals(34, row.size(), "行恒 34 键");
		assertTrue(row.has("operator_id") && row.has("role_data") && row.has("staff_no")
				&& row.has("self_delivery_fee_count") && row.has("distributor_ids")
				&& row.has("is_distributor_main") && row.has("total_fee_count"));
		assertEquals("array", row.path("role_data").path("type").asText());
		assertEquals("array", row.path("distributor_ids").path("type").asText());
		JsonNode roleRow = schemas.path("DatacubeDeliveryStaffRoleRow").path("properties");
		assertEquals(8, roleRow.size(), "角色行恒 8 键");
		assertTrue(roleRow.has("role_id") && roleRow.has("permission") && roleRow.has("role_source"));

		// 200 oneOf 4：成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DatacubeDeliveryStaffDataSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeDeliveryStaffDataActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 双形态：参数类型错误 + BadRequest（pageSize/日期/company_id）
		JsonNode oneOf400 =
				op.path("responses").path("400").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf400.size(), "400 oneOf 恒 2 形态");
		assertTrue(oneOf400.toString().contains("CompanysParamTypeMismatchEnvelope"));
		assertTrue(oneOf400.toString().contains("DatacubeDeliveryStaffDataBadRequestEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DatacubeCompanyDataUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}