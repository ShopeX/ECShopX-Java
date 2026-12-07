package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.SeckillActivityController;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillActivityInfoService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillActivityListService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillItemTicketService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillStoreTicketService;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 取消秒杀资格（DELETE /api/v1/h5app/wxapp/promotion/seckillactivity/cancelTicket）：
 * live /v3/api-docs/front 校验 分组默认 FrontToken、仅 seckill_ticket 可选 query、无 requestBody、
 * data 恒 1 键 status（布尔）、200/401/403/500 且无 422。
 */
@SpringBootTest(
		classes = PromotionsFrontSeckillActivitySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontSeckillActivitySpecTest {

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
		SeckillActivityController promotionsFrontV1SeckillActivity() {
			return new SeckillActivityController(
					Mockito.mock(WxappSeckillItemTicketService.class),
					Mockito.mock(WxappSeckillActivityInfoService.class),
					Mockito.mock(WxappSeckillActivityListService.class),
					Mockito.mock(WxappSeckillStoreTicketService.class),
					Mockito.mock(MessageSource.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontSeckillActivityOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths")
						.path("/api/v1/h5app/wxapp/promotion/seckillactivity/cancelTicket")
						.path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.seckillactivity.cancelTicket", op.path("operationId").asText());
		assertEquals("取消秒杀资格", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-秒杀"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "DELETE 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 seckill_ticket");
		assertEquals("seckill_ticket", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean());

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataProps = schemas.path("PromotionsFrontSeckillCancelTicketData").path("properties");
		assertEquals(Set.of("status"), fieldNames(dataProps));
		assertEquals("boolean", dataProps.path("status").path("type").asText());
		assertTrue(dataProps.path("status").path("description").asText().contains("同样返回 true"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "票据无效静默忽略，无 422");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的秒杀资格（1952）
		JsonNode tkOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/seckillactivity/geticket").path("get");
		assertFalse(tkOp.isMissingNode(), "秒杀资格 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.seckillactivity.geticket", tkOp.path("operationId").asText());
		assertEquals("秒杀资格", tkOp.path("summary").asText());
		assertTrue(tkOp.path("security").get(0).has("FrontToken"));
		assertTrue(tkOp.path("requestBody").isMissingNode());
		Set<String> tkRequired = new LinkedHashSet<>();
		Set<String> tkOptional = new LinkedHashSet<>();
		for (JsonNode p : tkOp.path("parameters")) {
			(p.path("required").asBoolean() ? tkRequired : tkOptional).add(p.path("name").asText());
		}
		assertEquals(Set.of("seckill_id", "item_id"), tkRequired);
		assertEquals(Set.of("num"), tkOptional);
		JsonNode tkData = schemas.path("PromotionsFrontSeckillItemTicketData").path("properties");
		assertEquals(Set.of("ticket"), fieldNames(tkData));
		assertEquals(2, tkData.path("ticket").path("oneOf").size(), "Hashids 串或布尔");
		assertTrue(tkData.path("ticket").path("oneOf").toString().contains("boolean"));
		assertEquals(
				2, schemas.path("PromotionsFrontSeckillItemTicketParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontSeckillItemTicketBizFailData").path("properties").size());
		assertEquals(3, tkOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(5, tkOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertTrue(tkOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(tkOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(tkOp.toString().contains("additionalProp"));

		// 同控制器的秒杀详情（1953）：方法级 @FrontNoAuth → security=[]
		JsonNode infoOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/seckillactivity/getinfo").path("get");
		assertFalse(infoOp.isMissingNode(), "秒杀详情 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.seckillactivity.getinfo", infoOp.path("operationId").asText());
		assertEquals("秒杀详情", infoOp.path("summary").asText());
		assertTrue(infoOp.path("security").isArray(), "security 必须是数组");
		assertEquals(0, infoOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(infoOp.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> infoQuery = new LinkedHashSet<>();
		Set<String> infoHeader = new LinkedHashSet<>();
		for (JsonNode p : infoOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "本端点全部入参可选");
			("header".equals(p.path("in").asText()) ? infoHeader : infoQuery).add(p.path("name").asText());
		}
		assertEquals(
				Set.of("seckill_id", "page", "pageSize", "appid", "company_id", "open_id", "union_id"),
				infoQuery);
		assertEquals(Set.of("authorizer-appid", "Accept-Language"), infoHeader);

		JsonNode infoData = schemas.path("PromotionsFrontSeckillInfoData").path("properties");
		assertEquals(
				Set.of(
						"seckill_id", "company_id", "activity_name", "activity_start_time", "activity_end_time",
						"activity_release_time", "distributor_id", "seckill_type", "member_tag_ids",
						"member_tag_mode", "limit_total_money", "limit_money", "validity_period", "ad_pic",
						"description", "is_activity_rebate", "is_free_shipping", "item_type", "use_bound",
						"otherext", "source_type", "source_id", "created", "updated", "disabled", "items",
						"status", "last_seconds", "activity_start_date", "activity_end_date",
						"activity_release_date", "created_date", "updated_date", "total_count", "cur"),
				fieldNames(infoData));
		assertEquals("array", infoData.path("distributor_id").path("type").asText());
		assertEquals("string", infoData.path("distributor_id").path("items").path("type").asText());
		assertEquals("string", infoData.path("is_activity_rebate").path("type").asText(), "布尔转字符串");
		assertEquals("string", infoData.path("is_free_shipping").path("type").asText());
		assertTrue(infoData.path("status").path("enum").toString().contains("in_the_notice"));
		assertTrue(infoData.path("last_seconds").path("description").asText().contains("条件键"));
		assertTrue(infoData.path("items").path("items").path("$ref").asText()
				.endsWith("PromotionsFrontSeckillInfoItem"));
		assertTrue(infoData.path("cur").path("$ref").asText().endsWith("PromotionsFrontSeckillInfoCur"));

		JsonNode itemProps = schemas.path("PromotionsFrontSeckillInfoItem").path("properties");
		assertEquals(135, itemProps.size(), "关联侧保留 14 + 列表行 103 + logistics_store + 药品 17");
		assertTrue(itemProps.has("activity_price"), "activity_price 被列表行覆盖为 null，仍须列出");
		assertTrue(itemProps.path("activity_price").path("description").asText().contains("恒 null"));
		assertTrue(itemProps.has("itemId") && itemProps.has("companyId"), "camelCase 镜像恒写入");
		assertTrue(itemProps.has("logistics_store") && itemProps.has("max_num"));
		assertEquals(11, schemas.path("PromotionsFrontSeckillInfoTypeLabel").path("properties").size());
		assertEquals(3, schemas.path("PromotionsFrontSeckillInfoMaterial").path("properties").size());
		assertEquals(8, schemas.path("PromotionsFrontSeckillInfoCur").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontSeckillInfoBizFailData").path("properties").size());

		assertEquals(2, infoOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(4, infoOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertFalse(infoOp.path("responses").path("401").isMissingNode());
		assertFalse(infoOp.path("responses").path("500").isMissingNode());
		assertTrue(infoOp.path("responses").path("400").isMissingNode(), "本端点不做参数校验");
		assertTrue(infoOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(infoOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(infoOp.toString().contains("additionalProp"));

		// 同控制器的秒杀列表（1954）：方法级 @FrontNoAuth → security=[]
		JsonNode listOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/seckillactivity/getlist").path("get");
		assertFalse(listOp.isMissingNode(), "秒杀列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.seckillactivity.getlist", listOp.path("operationId").asText());
		assertEquals("秒杀列表", listOp.path("summary").asText());
		assertTrue(listOp.path("security").isArray());
		assertEquals(0, listOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(listOp.path("requestBody").isMissingNode());

		Set<String> listQuery = new LinkedHashSet<>();
		Set<String> listHeader = new LinkedHashSet<>();
		for (JsonNode p : listOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "本端点全部入参可选");
			("header".equals(p.path("in").asText()) ? listHeader : listQuery).add(p.path("name").asText());
		}
		assertEquals(
				Set.of(
						"status", "item_type", "seckill_type", "page", "pageSize",
						"appid", "company_id", "open_id", "union_id"),
				listQuery);
		assertEquals(Set.of("authorizer-appid", "Accept-Language"), listHeader);

		assertEquals(
				Set.of("total_count", "list", "cur"),
				fieldNames(schemas.path("PromotionsFrontSeckillListData").path("properties")));
		JsonNode rowProps = schemas.path("PromotionsFrontSeckillListRow").path("properties");
		assertEquals(33, rowProps.size(), "26 基础键 + status + last_seconds + 5 *_date");
		assertFalse(rowProps.has("total_count"), "列表行内无 total_count");
		assertTrue(rowProps.path("items").path("items").path("$ref").asText()
				.endsWith("PromotionsFrontSeckillInfoItem"));
		assertTrue(rowProps.path("items").path("description").asText().contains("不过滤 is_show"));
		assertTrue(rowProps.path("disabled").path("description").asText().contains("恒 false"));
		assertEquals("string", rowProps.path("is_activity_rebate").path("type").asText());
		assertEquals("array", rowProps.path("distributor_id").path("type").asText());
		assertTrue(schemas.path("PromotionsFrontSeckillListData").path("properties")
				.path("total_count").path("description").asText().contains("人群过滤前"));
		assertTrue(schemas.path("PromotionsFrontSeckillListData").path("properties")
				.path("cur").path("$ref").asText().endsWith("PromotionsFrontSeckillInfoCur"));
		assertEquals(
				2, schemas.path("PromotionsFrontSeckillListBizFailData").path("properties").size());

		assertEquals(2, listOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(4, listOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertFalse(listOp.path("responses").path("401").isMissingNode());
		assertFalse(listOp.path("responses").path("500").isMissingNode());
		assertTrue(listOp.path("responses").path("400").isMissingNode(), "本端点不做参数校验");
		assertTrue(listOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(listOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(listOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}