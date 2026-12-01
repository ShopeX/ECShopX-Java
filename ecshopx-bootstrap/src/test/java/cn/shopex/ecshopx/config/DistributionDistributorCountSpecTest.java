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

/** #555 获取店铺统计：live /v3/api-docs/admin 校验 AdminBearer、distributorId path（正则剥离）、成功 data oneOf 2（5 键指标 + 空数组）、200 oneOf 4（成功 + ApiResult 包装 422 + Dingo 业务失败 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionDistributorCountSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionDistributorCountSpecTest {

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
	void distributionDistributorCountOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		// 路由正则 {distributorId:\d+} 被 springdoc 剥离为 {distributorId}
		JsonNode op = root.path("paths").path("/api/v1/distributor/count/{distributorId}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.distributor.count", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销店铺"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 distributorId 一个 path 参数；request hidden；无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 distributorId 一个 path 参数");
		assertEquals("distributorId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data oneOf 2：5 键指标 + 空数组
		JsonNode dataOneOf =
				schemas.path("DistributionDistributorCountSuccessEnvelope").path("properties").path("data").path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 恒 2 形态");
		assertTrue(dataOneOf.toString().contains("DistributionDistributorCountData"));
		assertTrue(dataOneOf.toString().contains("DistributionDistributorCountEmptyArray"));
		assertEquals(5, schemas.path("DistributionDistributorCountData").path("properties").size(), "指标恒 5 键");

		// 200 oneOf 4：成功 + ApiResult 包装 422 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DistributionDistributorCountSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionDistributorCountFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionDistributorCountActivatedFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装（unauthorized=true）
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