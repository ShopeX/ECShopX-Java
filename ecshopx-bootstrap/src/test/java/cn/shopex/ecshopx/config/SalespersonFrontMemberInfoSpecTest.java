package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.salesperson.api.front.v1.SalespersonController;
import cn.shopex.ecshopx.salesperson.service.BindUserSalespersonRelationshipService;
import cn.shopex.ecshopx.salesperson.service.MemberH5SalespersonInfoService;
import cn.shopex.ecshopx.salesperson.service.SalespersonBaInfoUpdateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsDetailService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsListService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninQrcodeService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninValidService;
import cn.shopex.ecshopx.salesperson.service.SendSalespersonComplaintsService;
import cn.shopex.ecshopx.salesperson.service.UserSalespersonRelationshipReadService;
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
 * ECX-11429 会员端导购员信息（GET /api/v1/h5app/wxapp/salesperson）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth → FrontToken、无入参、**外层只有 data 无 code/msg**、
 * 未绑定仅 is_show、distributor_id 可为布尔 false、嵌入 400 而非 401。
 */
@SpringBootTest(
		classes = SalespersonFrontMemberInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SalespersonFrontMemberInfoSpecTest {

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
		SalespersonController salespersonBaFrontV1() {
			return new SalespersonController(
					Mockito.mock(BindUserSalespersonRelationshipService.class),
					Mockito.mock(SalespersonBaInfoUpdateService.class),
					Mockito.mock(SendSalespersonComplaintsService.class),
					Mockito.mock(SalespersonSigninValidService.class),
					Mockito.mock(SalespersonSigninQrcodeService.class),
					Mockito.mock(MemberH5SalespersonInfoService.class),
					Mockito.mock(SalespersonComplaintsDetailService.class),
					Mockito.mock(SalespersonComplaintsListService.class),
					Mockito.mock(UserSalespersonRelationshipReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void salespersonFrontMemberInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/salesperson").path("get");
		assertFalse(op.isMissingNode(), "导购员信息 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.info", op.path("operationId").asText());
		assertEquals("获取导购员信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-导购员"));

		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode());

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontMemberInfoSuccessEnvelope").path("properties")),
				"外层只有 data，无 code/msg");
		JsonNode data = schemas.path("SalespersonFrontMemberInfoData").path("properties");
		assertEquals(32, data.size(), "is_show/is_friend/distributor + 详情 25 + 条件 4");
		assertTrue(data.path("is_show").path("description").asText().contains("恒在"));
		assertTrue(data.path("is_friend").path("description").asText().contains("条件键"));
		assertEquals(2, data.path("distributor_id").path("oneOf").size(), "字符串或布尔 false");
		assertTrue(data.path("distributor_id").path("oneOf").toString().contains("boolean"));
		assertEquals(2, data.path("distributor").path("oneOf").size(), "店铺行对象或空数组");
		assertTrue(data.path("distributor").path("oneOf").toString().contains("DistributionAdminListRow"));
		assertEquals("string", data.path("salesperson_id").path("type").asText());
		assertEquals("string", data.path("company_id").path("type").asText());
		assertTrue(data.path("name").path("description").asText().contains("解密"));
		assertEquals(2, data.path("store_type").path("enum").size());
		assertEquals(
				2, schemas.path("SalespersonFrontMemberInfoParamFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode());
		assertTrue(op.path("description").asText().contains("没有 code/msg"));
		assertTrue(op.path("description").asText().contains("不是 401"));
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