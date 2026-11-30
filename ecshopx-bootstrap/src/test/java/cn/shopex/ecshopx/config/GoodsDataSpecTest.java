package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.GoodsDataController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.goodsdata.AdminGoodsDataListService;
import cn.shopex.ecshopx.datacube.service.goodsdata.AdminGoodsDataParamBuilder;
import cn.shopex.ecshopx.datacube.service.goodsdata.GoodsDataExportFacadeService;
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

/** #505 获取商品统计数据：live /v3/api-docs/admin 校验 AdminBearer、5 隐式 query（全 String）、Dingo 仅 data 信封双分支（列表行 7 键含总计行 / 导出 status=true）、200 oneOf 5、400 日期格式、401 双形态。 */
@SpringBootTest(
		classes = GoodsDataSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class GoodsDataSpecTest {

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
		GoodsDataController goodsDataController() {
			return new GoodsDataController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(AdminGoodsDataParamBuilder.class),
					Mockito.mock(AdminGoodsDataListService.class),
					Mockito.mock(GoodsDataExportFacadeService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void goodsDataOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/goodsdata").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("datacube.goods.data", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方商品统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 5 个隐式 query 参数，全 String，均可选
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size(), "应有 5 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
			assertEquals("string", p.path("schema").path("type").asText());
		}
		String ps = params.toString();
		assertTrue(ps.contains("start") && ps.contains("end") && ps.contains("order_class")
				&& ps.contains("act_id") && ps.contains("export"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 列表分支：Dingo 仅 data；data 恒 1 键 list；行恒 7 键
		JsonNode listEnvelope = schemas.path("DatacubeGoodsDataListSuccessEnvelope");
		assertEquals(1, listEnvelope.path("properties").size(), "Dingo 信封仅 data 键");
		JsonNode listData = schemas.path("DatacubeGoodsDataListData").path("properties");
		assertEquals(1, listData.size(), "列表 data 恒 1 键");
		assertTrue(listData.has("list"));
		assertFalse(listData.has("total_count"), "列表分支无 total_count");
		JsonNode row = schemas.path("DatacubeGoodsDataRow").path("properties");
		assertEquals(7, row.size(), "行恒 7 键");
		assertTrue(row.has("no") && row.has("sap_code") && row.has("top_level")
				&& row.has("product") && row.has("quantity") && row.has("fix_price")
				&& row.has("settle_price"));
		assertEquals("string", row.path("fix_price").path("type").asText(), "fix_price 为元字符串");

		// 导出分支：data 恒 1 键 status
		JsonNode exportData = schemas.path("DatacubeGoodsDataExportData").path("properties");
		assertEquals(1, exportData.size(), "导出 data 恒 1 键");
		assertTrue(exportData.has("status"));
		assertEquals("boolean", exportData.path("status").path("type").asText());

		// 200 oneOf 5：列表 + 导出 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(5, oneOf200.size(), "200 oneOf 恒 5 形态");
		assertTrue(oneOf200.toString().contains("DatacubeGoodsDataListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeGoodsDataExportSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeGoodsDataActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 单形态：日期格式无效
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("DatacubeCompanyDataDateBadRequestEnvelope"));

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