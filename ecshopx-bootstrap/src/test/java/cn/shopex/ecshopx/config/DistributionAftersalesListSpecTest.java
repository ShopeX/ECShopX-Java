package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.distribution.CompanyMapGeocodePort;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorController;
import cn.shopex.ecshopx.distribution.service.DistributeCountReadService;
import cn.shopex.ecshopx.distribution.service.DistributorAdminListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributorBatchStatusService;
import cn.shopex.ecshopx.distribution.service.DistributorCreateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorCreateParamNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorCreateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorDefaultSetRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorDefaultSetService;
import cn.shopex.ecshopx.distribution.service.DistributorDeliveryDistanceQueryService;
import cn.shopex.ecshopx.distribution.service.DistributorDeliveryDistanceUpdateService;
import cn.shopex.ecshopx.distribution.service.DistributorEasyListQueryService;
import cn.shopex.ecshopx.distribution.service.DistributorInfoAccessGate;
import cn.shopex.ecshopx.distribution.service.DistributorInfoQueryHandler;
import cn.shopex.ecshopx.distribution.service.DistributorInfoResolveService;
import cn.shopex.ecshopx.distribution.service.DistributorItemsCreateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorItemsExportOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsExportRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsListOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsListRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorItemsSaveOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsUpdateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorItemsUpdateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorListBackgroundRedisService;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryHandler;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
import cn.shopex.ecshopx.distribution.service.DistributorPaymentSubjectRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorPaymentSubjectService;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateOrchestrator;
import cn.shopex.ecshopx.distribution.service.DistributorBatchStatusService;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateParamNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorUpdateRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorWxaCodeOrchestrator;
import cn.shopex.ecshopx.distribution.service.OfflineAftersalesDistributorListService;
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

/** #584 获取可退货店铺列表（GET）：live /v3/api-docs/admin 校验 AdminBearer、6 query（request hidden、无 requestBody）、成功 data 2 键（list 复用门店行 89 键 + total_count）、200 oneOf 3（成功 + Dingo 422/403 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionAftersalesListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionAftersalesListSpecTest {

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
		DistributorController distributorController() {
			return new DistributorController(
					Mockito.mock(DistributorCreateRequestGate.class),
					Mockito.mock(DistributorCreateParamNormalizer.class),
					Mockito.mock(DistributorCreateOrchestrator.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper(),
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DistributorMenuPermissionService.class),
					Mockito.mock(DistributorListQueryHandler.class),
					Mockito.mock(DistributorInfoAccessGate.class),
					Mockito.mock(DistributorInfoQueryHandler.class),
					Mockito.mock(DistributorUpdateRequestGate.class),
					Mockito.mock(DistributorUpdateParamNormalizer.class),
					Mockito.mock(DistributorUpdateOrchestrator.class),
					Mockito.mock(DistributorBatchStatusService.class),
					Mockito.mock(DistributorPaymentSubjectRequestGate.class),
					Mockito.mock(DistributorPaymentSubjectService.class),
					Mockito.mock(DistributorInfoResolveService.class),
					Mockito.mock(DistributeCountReadService.class),
					Mockito.mock(DistributorWxaCodeOrchestrator.class),
					Mockito.mock(DistributorEasyListQueryService.class),
					Mockito.mock(DistributorItemsCreateRequestGate.class),
					Mockito.mock(DistributorItemsListRequestGate.class),
					Mockito.mock(DistributorItemsListOrchestrator.class),
					Mockito.mock(DistributorItemsSaveOrchestrator.class),
					Mockito.mock(DistributorItemsExportRequestGate.class),
					Mockito.mock(DistributorItemsExportOrchestrator.class),
					Mockito.mock(DistributorItemsDeleteService.class),
					Mockito.mock(DistributorItemsUpdateRequestGate.class),
					Mockito.mock(DistributorItemsUpdateOrchestrator.class),
					Mockito.mock(DistributorDefaultSetRequestGate.class),
					Mockito.mock(DistributorDefaultSetService.class),
					Mockito.mock(DistributorAdminListCoreService.class),
					Mockito.mock(DistributorDeliveryDistanceUpdateService.class),
					Mockito.mock(DistributorDeliveryDistanceQueryService.class),
					Mockito.mock(OfflineAftersalesDistributorListService.class),
					Mockito.mock(LangueProperties.class),
					Mockito.mock(CompanyMapGeocodePort.class),
					Mockito.mock(DistributorListBackgroundRedisService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionAftersalesListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributors/aftersales").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.aftersales.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销店铺"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 query 参数（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "应 6 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			names.add(p.path("name").asText());
		}
		assertTrue(names.contains("distributor_id"), "distributor_id");
		assertTrue(names.contains("merchant_id"), "merchant_id");
		assertTrue(names.contains("is_selected"), "is_selected");
		assertTrue(names.contains("distributor_name"), "distributor_name");
		assertTrue(names.contains("page"), "page");
		assertTrue(names.contains("pageSize"), "pageSize");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 list/total_count；list 复用门店行 89 键
		JsonNode dataProps = schemas.path("DistributionAftersalesListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("list") && dataProps.has("total_count"), "list/total_count");
		assertTrue(dataProps.path("list").path("items").path("$ref").asText().contains("DistributionAdminListRow"),
				"list 复用管理端门店行");
		assertEquals(89, schemas.path("DistributionAdminListRow").path("properties").size(), "门店行恒 89 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionAftersalesListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionAftersalesListActivatedFailEnvelope"));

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