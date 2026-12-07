package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.salesperson.api.front.v1.ShopSalespersonController;
import cn.shopex.ecshopx.salesperson.service.SalespersonRelShopListService;
import cn.shopex.ecshopx.salesperson.service.ShopSalespersonCheckDistributorIsValidService;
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
 * ECX-11429 校验导购员店铺（GET /api/v1/h5app/wxapp/salesperson/distributor/is_valid）：
 * live /v3/api-docs/front 校验 @QywxSalespersonAuth → security=[]、两个必填 query + 两个 header、
 * **外层只有 data 无 code/msg**、data 恒 status 布尔、非法 ID 返回 false 而非报错。
 */
@SpringBootTest(
		classes = SalespersonFrontDistributorIsValidSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SalespersonFrontDistributorIsValidSpecTest {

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
		ShopSalespersonController salespersonShopFrontV1() {
			return new ShopSalespersonController(
					Mockito.mock(ShopSalespersonCheckDistributorIsValidService.class),
					Mockito.mock(SalespersonRelShopListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void salespersonFrontDistributorIsValidOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/h5app/wxapp/salesperson/distributor/is_valid").path("get");
		assertFalse(op.isMissingNode(), "店铺校验 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.distributor.isvalid", op.path("operationId").asText());
		assertEquals("校验导购员的店铺信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-导购店铺"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@QywxSalespersonAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				header.add(p.path("name").asText());
			} else {
				assertTrue(p.path("required").asBoolean(), "两个业务 ID 必填");
				query.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("salesperson_id", "distributor_id"), query);
		assertEquals(Set.of("x-wxapp-session", "salesperson-type"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontDistributorIsValidSuccessEnvelope").path("properties")));
		JsonNode data = schemas.path("SalespersonFrontDistributorIsValidData").path("properties");
		assertEquals(Set.of("status"), fieldNames(data));
		assertEquals("boolean", data.path("status").path("type").asText());
		assertTrue(data.path("status").path("description").asText().contains("均不报错"));
		assertEquals(
				2, schemas.path("SalespersonFrontDistributorIsValidParamFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("SalespersonFrontQywxAuth401Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "本端点无 422");
		assertTrue(op.path("description").asText().contains("不取鉴权结果里的 salesperson_id"));
		assertTrue(op.path("description").asText().contains("回落"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的导购店铺列表（1984）
		JsonNode dlOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/distributorlist").path("get");
		assertFalse(dlOp.isMissingNode(), "导购店铺列表 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.distributorlist", dlOp.path("operationId").asText());
		assertEquals("获取导购店铺列表", dlOp.path("summary").asText());
		assertTrue(dlOp.path("security").isArray());
		assertEquals(0, dlOp.path("security").size());
		assertTrue(dlOp.path("requestBody").isMissingNode());

		Set<String> dlQuery = new LinkedHashSet<>();
		String dlPageSizeDefault = null;
		String dlPageSizeType = null;
		for (JsonNode p : dlOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				assertFalse(p.path("required").asBoolean());
				dlQuery.add(p.path("name").asText());
				if ("pageSize".equals(p.path("name").asText())) {
					dlPageSizeDefault = p.path("schema").path("default").asText();
					dlPageSizeType = p.path("schema").path("type").asText();
				}
			}
		}
		assertEquals(Set.of("page", "pageSize", "store_type", "store_name"), dlQuery);
		assertEquals("500", dlPageSizeDefault, "pageSize 缺省 500");
		assertEquals("integer", dlPageSizeType, "int 绑定");

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontDistributorListSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("SalespersonFrontDistributorListData").path("properties")));
		JsonNode dlRow = schemas.path("SalespersonFrontDistributorListRow").path("properties");
		assertEquals(9, dlRow.size());
		assertFalse(dlRow.has("tagname"), "本端点不输出 tagname");
		for (String k : new String[] {"shop_id", "salesperson_id", "company_id", "store_type",
				"address", "store_name", "distributor_id", "shop_logo", "hour"}) {
			assertEquals("string", dlRow.path(k).path("type").asText(), k + " 应为字符串");
		}
		assertTrue(dlRow.path("hour").path("description").asText().contains("恒「未知」"));
		assertEquals(
				2, schemas.path("SalespersonFrontDistributorListParamFailData").path("properties").size());
		assertEquals(
				Set.of("code", "msg"),
				fieldNames(schemas.path("SalespersonFrontDistributorListTypeMismatch400Envelope")
						.path("properties")));

		JsonNode dlOk = dlOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, dlOk.path("schema").path("oneOf").size());
		assertEquals(4, dlOk.path("examples").size());
		assertFalse(dlOp.path("responses").path("400").isMissingNode(), "int 绑定有真实 400");
		assertTrue(dlOp.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("TypeMismatch400Envelope"));
		assertFalse(dlOp.path("responses").path("401").isMissingNode());
		assertFalse(dlOp.path("responses").path("500").isMissingNode());
		assertTrue(dlOp.path("responses").path("422").isMissingNode());
		assertTrue(dlOp.path("description").asText().contains("pageSize≤0 → 不分页返回全量"));
		assertFalse(dlOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}