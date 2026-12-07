package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.supplier.api.front.v1.SupplierController;
import cn.shopex.ecshopx.supplier.api.front.v1.SupplierOrderController;
import cn.shopex.ecshopx.supplier.service.SupplierInfoService;
import cn.shopex.ecshopx.supplier.service.front.SupplierBuyerOrderPayStatusService;
import cn.shopex.ecshopx.supplier.service.front.SupplierOrderOfflinePayInfoService;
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
 * ECX-11429 线下支付信息（GET /api/v1/h5app/wxapp/order/get_offline_pay_info）：
 * live /v3/api-docs/front 校验**响应根为数组（无 ApiResult 信封）**、
 * 业务失败为嵌入 422、鉴权失败为真实 401/403。
 */
@SpringBootTest(
		classes = SupplierFrontOfflinePayInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SupplierFrontOfflinePayInfoSpecTest {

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
		SupplierController supplierFrontV1Supplier() {
			return new SupplierController(Mockito.mock(SupplierInfoService.class));
		}

		@Bean
		SupplierOrderController supplierFrontV1SupplierOrder() {
			return new SupplierOrderController(
					Mockito.mock(SupplierBuyerOrderPayStatusService.class),
					Mockito.mock(SupplierOrderOfflinePayInfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void supplierFrontOfflinePayInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/get_offline_pay_info").path("get");
		assertFalse(op.isMissingNode(), "线下支付信息 GET operation 应存在");
		assertEquals("h5app.wxapp.order.get_offline_pay_info", op.path("operationId").asText());
		assertEquals("线下支付信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-供应商订单"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			assertEquals("string", p.path("schema").path("type").asText());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("order_id"), query);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_fee", "supplier_id", "bank_name", "bank_account"),
				fieldNames(schemas.path("SupplierFrontOfflinePayInfoEntry").path("properties")));
		assertEquals(
				"number",
				schemas.path("SupplierFrontOfflinePayInfoEntry").path("properties")
						.path("total_fee").path("type").asText(),
				"BigDecimal → number");
		assertEquals(
				"integer",
				schemas.path("SupplierFrontOfflinePayInfoEntry").path("properties")
						.path("supplier_id").path("type").asText());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf = ok.path("schema").path("oneOf");
		assertEquals(2, oneOf.size());
		assertEquals("array", oneOf.get(0).path("type").asText(), "成功根为数组，无 ApiResult 信封");
		assertEquals(
				"#/components/schemas/SupplierFrontOfflinePayInfoEntry",
				oneOf.get(0).path("items").path("$ref").asText());
		assertEquals(3, ok.path("examples").size());

		JsonNode bizData = schemas.path("SupplierFrontOfflinePayInfoBizFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(bizData));
		assertEquals(2, bizData.path("message").path("enum").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("SupplierFrontUnauthorized401Data").path("properties")));
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("SupplierFrontDisabled403Data").path("properties")));

		assertTrue(op.path("responses").path("400").isMissingNode(), "String 绑定且 badRequest=NONE");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("响应根为数组"));
		assertTrue(op.path("description").asText().contains("一次性计入的运费"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同 bundle 的供应商信息（2005）：裸 data 信封，无 code/msg
		JsonNode siOp = root.path("paths").path("/api/v1/h5app/wxapp/supplier/get_supplier_info").path("get");
		assertFalse(siOp.isMissingNode(), "供应商信息 GET operation 应存在");
		assertEquals("h5app.wxapp.supplier.get_supplier_info", siOp.path("operationId").asText());
		assertEquals("供应商信息", siOp.path("summary").asText());
		assertTrue(siOp.path("tags").toString().contains("H5-供应商"));
		assertTrue(siOp.path("security").get(0).has("FrontToken"));
		assertTrue(siOp.path("requestBody").isMissingNode());

		Set<String> siQuery = new LinkedHashSet<>();
		for (JsonNode p : siOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			assertEquals("string", p.path("schema").path("type").asText());
			siQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("supplier_id"), siQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SupplierFrontSupplierInfoSuccessEnvelope").path("properties")),
				"裸 data 信封，无 code/msg");
		assertEquals(
				Set.of("wechat_qrcode", "service_tel", "supplier_name"),
				fieldNames(schemas.path("SupplierFrontSupplierInfoData").path("properties")));
		JsonNode siBiz = schemas.path("SupplierFrontSupplierInfoBizFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(siBiz));
		assertEquals("供应商ID错误", siBiz.path("message").path("example").asText());

		JsonNode siOk = siOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, siOk.path("schema").path("oneOf").size());
		assertEquals(3, siOk.path("examples").size());
		assertTrue(siOp.path("responses").path("400").isMissingNode());
		assertTrue(siOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(siOp.path("responses").path("401").isMissingNode());
		assertFalse(siOp.path("responses").path("403").isMissingNode());
		assertFalse(siOp.path("responses").path("500").isMissingNode());
		assertTrue(siOp.path("description").asText().contains("实为 supplier.operator_id"));
		assertTrue(siOp.path("description").asText().contains("不校验 user_id"));
		assertFalse(siOp.toString().contains("additionalProp"));

		// 同控制器的已转账（2006）：body 含键即覆盖 query；data 为更新前 126 键快照
		JsonNode spOp = root.path("paths").path("/api/v1/h5app/wxapp/supplier/set_order_pay_status").path("post");
		assertFalse(spOp.isMissingNode(), "已转账 POST operation 应存在");
		assertEquals("h5app.wxapp.supplier.set_order_pay_status", spOp.path("operationId").asText());
		assertEquals("已转账", spOp.path("summary").asText());
		assertTrue(spOp.path("security").get(0).has("FrontToken"));

		JsonNode spRb = spOp.path("requestBody");
		assertFalse(spRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(spRb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(spRb.path("content")));
		assertEquals(
				Set.of("order_id"),
				fieldNames(schemas.path("SupplierFrontSetOrderPayStatusBody").path("properties")));
		assertTrue(schemas.path("SupplierFrontSetOrderPayStatusBody").path("properties")
				.path("order_id").path("description").asText().contains("含本键即优先于 query"));

		Set<String> spQuery = new LinkedHashSet<>();
		for (JsonNode p : spOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			spQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("order_id"), spQuery);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SupplierFrontSetOrderPayStatusSuccessEnvelope").path("properties")));
		JsonNode spData = schemas.path("SupplierFrontSetOrderPayStatusData").path("properties");
		assertEquals(126, spData.size(), "toServiceOrderData 126 键");
		assertEquals("integer", spData.path("order_id").path("type").asText(), "本端点无字符串覆写");
		assertEquals("integer", spData.path("company_id").path("type").asText());
		assertEquals("NOTPAY", spData.path("order_status").path("example").asText());
		assertEquals("array", spData.path("discount_info").path("type").asText());
		assertEquals(
				2, schemas.path("SupplierFrontSetOrderPayStatusBizFailData").path("properties").size());

		JsonNode spOk = spOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, spOk.path("schema").path("oneOf").size());
		assertEquals(4, spOk.path("examples").size());
		assertTrue(spOp.path("responses").path("400").isMissingNode(), "String 绑定且 badRequest=NONE");
		assertTrue(spOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(spOp.path("responses").path("401").isMissingNode());
		assertFalse(spOp.path("responses").path("403").isMissingNode());
		assertFalse(spOp.path("responses").path("500").isMissingNode());
		assertTrue(spOp.path("description").asText().contains("更新前的订单快照 126 键"));
		assertTrue(spOp.path("description").asText().contains("WAIT_PAID_CONFIRM"));
		assertFalse(spOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}