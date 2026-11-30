package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.operatorcart.OperatorCartCouponPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartDataListFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartFastBuyFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartPointPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartScanBarcodeFacade;
import cn.shopex.ecshopx.companys.api.admin.v1.OperatorCartController;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartAddDataService;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartDeleteDataService;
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

/** #392 管理员购物车更新：live /v3/api-docs/admin 校验操作级 requestBody 5 键、成功 data 恒 8 键与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorCartUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorCartUpdateSpecTest {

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
		OperatorCartController operatorCartController() {
			return new OperatorCartController(
					Mockito.mock(OperatorCartAddDataService.class),
					Mockito.mock(OperatorCartScanBarcodeFacade.class),
					Mockito.mock(OperatorCartDataListFacade.class),
					Mockito.mock(OperatorCartDeleteDataService.class),
					Mockito.mock(OperatorCartFastBuyFacade.class),
					Mockito.mock(OperatorCartCouponPreviewFacade.class),
					Mockito.mock(OperatorCartPointPreviewFacade.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void cartUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/cartdataupdate").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.cartdata.update", op.path("operationId").asText());

		// FlexibleBody Map 与 HttpServletRequest 均 hidden：无任何 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"双参数 hidden，不应有 parameters");

		// 操作级 requestBody：application/json + 文档专用 body schema（5 键）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "body 可省略（required=false）");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorCartUpdateBody"));
		assertFalse(requestBody.path("content").has("multipart/form-data"), "非 multipart 端点");

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorCartUpdateBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(5, bodyProps.size(), "请求体恒 5 键");
		assertTrue(bodyProps.has("cart_id") && bodyProps.has("item_id") && bodyProps.has("num")
				&& bodyProps.has("distributor_id") && bodyProps.has("is_checked"));
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.toString().contains("item_id"), "item_id 键必填");
		assertFalse(bodyRequired.toString().contains("distributor_id"),
				"distributor_id 无键存在校验（distributorIdPresent 恒 true）");

		// 成功 data：恒 8 键对象（更新无空数组分支）
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorCartUpdateData");
		JsonNode props = data.path("properties");
		assertEquals(8, props.size(), "data 恒 8 键");
		assertEquals("boolean", props.path("is_checked").path("type").asText());
		assertEquals("integer", props.path("num").path("type").asText());
		assertTrue(props.has("special_type") && props.has("operator_id") && props.has("cart_id"));
		JsonNode envelopeData =
				root.path("components").path("schemas").path("CompanysOperatorCartUpdateSuccessEnvelope")
						.path("properties").path("data");
		assertTrue(envelopeData.toString().contains("CompanysOperatorCartUpdateData"),
				"成功信封 data 引用 CompanysOperatorCartUpdateData");
		assertTrue(envelopeData.path("oneOf").isMissingNode(), "更新无空数组分支，data 非 oneOf");

		// 200 oneOf 含成功信封、Dingo 业务失败信封与 @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorCartUpdateSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorCartUpdateActivatedFailEnvelope"));

		// 失败响应齐备
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（类级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}