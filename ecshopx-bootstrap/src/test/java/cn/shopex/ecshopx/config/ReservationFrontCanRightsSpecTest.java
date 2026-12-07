package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.reservation.api.front.v1.ReservationController;
import cn.shopex.ecshopx.reservation.service.ReservationCreateService;
import cn.shopex.ecshopx.reservation.service.ReservationDateDayQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappGetRecordCountService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappLimitCheckService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappRecordListQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappTimelistQueryService;
import cn.shopex.ecshopx.reservation.service.WxappCanReservationRightsParamValidator;
import cn.shopex.ecshopx.reservation.service.WxappCanReservationRightsQueryService;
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
 * ECX-11429 获取可用预约项目（GET /api/v1/wxapp/can/reservation/rights）：live /v3/api-docs/front 校验
 * x-wxapp-session 鉴权 → security=[]（非分组默认 FrontToken）、必填 header + page/pageSize、
 * data 恒 1 键 list（无 total_count）、行 20 键、真实 401 为标准 ApiResult、嵌入 400/401/422。
 */
@SpringBootTest(
		classes = ReservationFrontCanRightsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ReservationFrontCanRightsSpecTest {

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
		ReservationController reservationWxappFrontV1() {
			return new ReservationController(
					Mockito.mock(ReservationCreateService.class),
					Mockito.mock(ReservationWxappLimitCheckService.class),
					Mockito.mock(WxappCanReservationRightsParamValidator.class),
					Mockito.mock(WxappCanReservationRightsQueryService.class),
					Mockito.mock(ReservationDateDayQueryService.class),
					Mockito.mock(ReservationWxappGetRecordCountService.class),
					Mockito.mock(ReservationWxappRecordListQueryService.class),
					Mockito.mock(ReservationWxappTimelistQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void reservationFrontCanRightsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wxapp/can/reservation/rights").path("get");
		assertFalse(op.isMissingNode(), "可用预约项目 GET operation 应存在");
		assertEquals("wxapp.can.reservation.rights.list", op.path("operationId").asText());
		assertEquals("获取可用预约项目", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("小程序-预约"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "x-wxapp-session 非分组默认 → security=[]");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertTrue(p.path("required").asBoolean(), "header 与分页参数均必填");
			("header".equals(p.path("in").asText()) ? header : query).add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "pageSize"), query);
		assertEquals(Set.of("x-wxapp-session"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("list"),
				fieldNames(schemas.path("ReservationFrontCanRightsData").path("properties")),
				"data 恒 1 键，无 total_count");
		JsonNode row = schemas.path("ReservationFrontCanRightsRow").path("properties");
		assertEquals(20, row.size(), "18 固定键 + 条件 label_id/label_name");
		assertEquals("integer", row.path("can_reservation").path("type").asText(), "数值 1/0 非布尔");
		assertEquals("string", row.path("order_id").path("type").asText(), "order_id 字符串化");
		assertTrue(row.path("total_surplus_num").path("description").asText().contains("-1"));
		assertTrue(row.path("mobile").path("description").asText().contains("解密"));
		assertTrue(row.path("label_id").path("description").asText().contains("条件键"));
		assertEquals(2, schemas.path("ReservationFrontCanRightsLabel").path("properties").size());
		assertEquals(
				2, schemas.path("ReservationFrontCanRightsParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("ReservationFrontWxappSessionFailData").path("properties").size());
		assertEquals(
				2, schemas.path("ReservationFrontWxappSessionFailData").path("properties")
						.path("status_code").path("enum").size(), "400/401 两种");
		assertEquals(
				Set.of("code", "msg"),
				fieldNames(schemas.path("ReservationFrontUnauthorized401Envelope").path("properties")),
				"真实 401 为标准 ApiResult");

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, ok.path("schema").path("oneOf").size());
		assertEquals(6, ok.path("examples").size());
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("ReservationFrontUnauthorized401Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("403").isMissingNode(), "无 @FrontAuth 禁用校验");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("分页后再过滤"));
		assertTrue(op.path("description").asText().contains("无 total_count"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的提交预约（1969）：@FlexibleBody 操作级 requestBody
		JsonNode createOp = root.path("paths").path("/api/v1/wxapp/reservation").path("post");
		assertFalse(createOp.isMissingNode(), "提交预约 POST operation 应存在");
		assertEquals("wxapp.reservation.create", createOp.path("operationId").asText());
		assertEquals("用户提交预约数据", createOp.path("summary").asText());
		assertTrue(createOp.path("security").isArray());
		assertEquals(0, createOp.path("security").size(), "x-wxapp-session 非分组默认");

		JsonNode rb = createOp.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertTrue(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("ReservationFrontCreateBody"));
		assertEquals(2, rb.path("content").path("application/json").path("examples").size());
		JsonNode body = schemas.path("ReservationFrontCreateBody").path("properties");
		assertEquals(11, body.size(), "只读 11 个 camelCase 键");
		Set<String> bodyRequired = new LinkedHashSet<>();
		for (JsonNode r : schemas.path("ReservationFrontCreateBody").path("required")) {
			bodyRequired.add(r.asText());
		}
		assertEquals(Set.of("shopId", "beginTime", "dateDay"), bodyRequired);

		Set<String> createQuery = new LinkedHashSet<>();
		Set<String> createHeader = new LinkedHashSet<>();
		for (JsonNode p : createOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
				createHeader.add(p.path("name").asText());
			} else {
				assertFalse(p.path("required").asBoolean(), "query 通道可选");
				createQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("x-wxapp-session"), createHeader);
		assertEquals(Set.of("shopId", "beginTime", "dateDay", "rightsId", "labelId"), createQuery);

		assertEquals(
				Set.of("status"),
				fieldNames(schemas.path("ReservationFrontCreateData").path("properties")));
		assertEquals("boolean", schemas.path("ReservationFrontCreateData").path("properties")
				.path("status").path("type").asText());
		assertEquals(
				2, schemas.path("ReservationFrontCreateBizFailData").path("properties").size());

		JsonNode createOk = createOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, createOk.path("schema").path("oneOf").size());
		assertEquals(6, createOk.path("examples").size());
		assertFalse(createOp.path("responses").path("401").isMissingNode());
		assertFalse(createOp.path("responses").path("500").isMissingNode());
		assertTrue(createOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(createOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(createOp.path("description").asText().contains("其他 Content-Type → 只用 body"));
		assertTrue(createOp.path("description").asText().contains("不返回 record_id"));
		assertFalse(createOp.toString().contains("additionalProp"));

		// 同控制器的可预约日期（1970）：data 直接为数组
		JsonNode dateOp = root.path("paths").path("/api/v1/wxapp/reservation/dateDay").path("get");
		assertFalse(dateOp.isMissingNode(), "可预约日期 GET operation 应存在");
		assertEquals("wxapp.reservation.dateday.list", dateOp.path("operationId").asText());
		assertEquals("获取可预约的具体日期", dateOp.path("summary").asText());
		assertTrue(dateOp.path("security").isArray());
		assertEquals(0, dateOp.path("security").size());
		assertTrue(dateOp.path("requestBody").isMissingNode());

		Set<String> dateQuery = new LinkedHashSet<>();
		Set<String> dateHeader = new LinkedHashSet<>();
		for (JsonNode p : dateOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
				dateHeader.add(p.path("name").asText());
			} else {
				assertFalse(p.path("required").asBoolean());
				dateQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("endDate"), dateQuery);
		assertEquals(Set.of("x-wxapp-session"), dateHeader);

		JsonNode dateEnvelope = schemas.path("ReservationFrontDateDaySuccessEnvelope").path("properties");
		assertEquals(Set.of("code", "msg", "data"), fieldNames(dateEnvelope));
		assertEquals("array", dateEnvelope.path("data").path("type").asText(), "data 直接为数组");
		assertTrue(dateEnvelope.path("data").path("items").path("$ref").asText()
				.endsWith("ReservationFrontDateDayRow"));
		JsonNode dateRow = schemas.path("ReservationFrontDateDayRow").path("properties");
		assertEquals(Set.of("date_week", "date_day", "timestamp", "date"), fieldNames(dateRow));
		assertEquals(7, dateRow.path("date_week").path("enum").size());
		assertTrue(dateRow.path("timestamp").path("description").asText().contains("不是当日零点"));
		assertTrue(dateRow.path("date_day").path("description").asText().contains("MM月dd日"));

		JsonNode dateOk = dateOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, dateOk.path("schema").path("oneOf").size());
		assertEquals(4, dateOk.path("examples").size());
		assertFalse(dateOp.path("responses").path("401").isMissingNode());
		assertFalse(dateOp.path("responses").path("500").isMissingNode());
		assertTrue(dateOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(dateOp.path("responses").path("422").isMissingNode(), "本端点无业务 422");
		assertTrue(dateOp.path("description").asText().contains("只能收窄"));
		assertFalse(dateOp.toString().contains("additionalProp"));

		// 同控制器的指定项目预约量（1971）
		JsonNode countOp = root.path("paths").path("/api/v1/wxapp/reservation/getCount").path("get");
		assertFalse(countOp.isMissingNode(), "预约量 GET operation 应存在");
		assertEquals("wxapp.reservation.getcount", countOp.path("operationId").asText());
		assertEquals("获取指定项目的预约量", countOp.path("summary").asText());
		assertTrue(countOp.path("security").isArray());
		assertEquals(0, countOp.path("security").size());
		assertTrue(countOp.path("requestBody").isMissingNode());

		Set<String> countQuery = new LinkedHashSet<>();
		Set<String> countHeader = new LinkedHashSet<>();
		for (JsonNode p : countOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
				countHeader.add(p.path("name").asText());
			} else {
				assertFalse(p.path("required").asBoolean());
				countQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("rights_id"), countQuery);
		assertEquals(Set.of("x-wxapp-session"), countHeader);

		assertEquals(
				Set.of("total_count"),
				fieldNames(schemas.path("ReservationFrontRecordCountData").path("properties")));
		assertTrue(schemas.path("ReservationFrontRecordCountData").path("properties")
				.path("total_count").path("description").asText().contains("rights_id IS NULL"));
		assertEquals(
				2, schemas.path("ReservationFrontRecordCountParamFailData").path("properties").size());

		JsonNode countOk = countOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, countOk.path("schema").path("oneOf").size());
		assertEquals(4, countOk.path("examples").size());
		assertFalse(countOp.path("responses").path("401").isMissingNode());
		assertFalse(countOp.path("responses").path("500").isMissingNode());
		assertTrue(countOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(countOp.path("responses").path("422").isMissingNode(), "本端点无业务 422");
		assertTrue(countOp.path("description").asText().contains("不是统计全部"));
		assertTrue(countOp.path("description").asText().contains("不含 not_to_shop / system"));
		assertFalse(countOp.toString().contains("additionalProp"));

		// 同控制器的预约记录列表（1972）
		JsonNode listOp = root.path("paths").path("/api/v1/wxapp/reservation/recordlist").path("get");
		assertFalse(listOp.isMissingNode(), "预约记录列表 GET operation 应存在");
		assertEquals("wxapp.reservation.recordlist", listOp.path("operationId").asText());
		assertEquals("获取预约记录列表", listOp.path("summary").asText());
		assertTrue(listOp.path("security").isArray());
		assertEquals(0, listOp.path("security").size());
		assertTrue(listOp.path("requestBody").isMissingNode());

		String listPageSizeDefault = null;
		Set<String> listQuery = new LinkedHashSet<>();
		for (JsonNode p : listOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
			} else {
				assertFalse(p.path("required").asBoolean());
				listQuery.add(p.path("name").asText());
				if ("pageSize".equals(p.path("name").asText())) {
					listPageSizeDefault = p.path("schema").path("default").asText();
				}
			}
		}
		assertEquals(Set.of("page", "pageSize"), listQuery);
		assertEquals("1", listPageSizeDefault, "pageSize 缺省 1");

		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("ReservationFrontRecordListData").path("properties")));
		assertEquals("integer", schemas.path("ReservationFrontRecordListData").path("properties")
				.path("total_count").path("type").asText());
		JsonNode listRow = schemas.path("ReservationFrontRecordListRow").path("properties");
		assertEquals(23, listRow.size(), "22 固定键 + 条件 imageUrl");
		assertTrue(listRow.has("recordId") && listRow.has("resourceLevelId"), "camelCase 键");
		assertEquals(5, listRow.path("status").path("enum").size(), "不过滤 status");
		assertTrue(listRow.path("imageUrl").path("description").asText().contains("条件键"));
		assertTrue(listRow.path("imageUrl").path("description").asText().contains("不带 company_id"));

		JsonNode listOk = listOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, listOk.path("schema").path("oneOf").size());
		assertEquals(4, listOk.path("examples").size());
		assertFalse(listOp.path("responses").path("401").isMissingNode());
		assertFalse(listOp.path("responses").path("500").isMissingNode());
		assertTrue(listOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(listOp.path("responses").path("422").isMissingNode(), "无参数失败与业务 422");
		assertTrue(listOp.path("description").asText().contains("pageSize 缺省 1"));
		assertFalse(listOp.toString().contains("additionalProp"));

		// 同控制器的可预约时段（1973）：data 两形态
		JsonNode timeOp = root.path("paths").path("/api/v1/wxapp/reservation/timelist").path("get");
		assertFalse(timeOp.isMissingNode(), "可预约时段 GET operation 应存在");
		assertEquals("wxapp.reservation.timelist", timeOp.path("operationId").asText());
		assertEquals("获取可预约的时段", timeOp.path("summary").asText());
		assertTrue(timeOp.path("security").isArray());
		assertEquals(0, timeOp.path("security").size());
		assertTrue(timeOp.path("requestBody").isMissingNode());

		Set<String> timeQuery = new LinkedHashSet<>();
		for (JsonNode p : timeOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
			} else {
				assertFalse(p.path("required").asBoolean(), "无效入参返回空数组而非报错");
				timeQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("shopId", "dateDay", "labelId", "levelId"), timeQuery);

		assertEquals(
				Set.of("timeData", "resourceName", "maxLimitDay", "minLimitHour"),
				fieldNames(schemas.path("ReservationFrontTimelistNoLabelData").path("properties")));
		assertEquals(
				Set.of("begin", "end"),
				fieldNames(schemas.path("ReservationFrontTimelistSlice").path("properties")));
		JsonNode slot = schemas.path("ReservationFrontTimelistSlot").path("properties");
		assertEquals(Set.of("begin_time", "end_time", "status", "level"), fieldNames(slot));
		assertEquals(2, slot.path("status").path("enum").size());
		assertTrue(slot.path("level").path("description").asText().contains("动态键"));
		assertEquals(19, schemas.path("ReservationFrontTimelistLevelValue").path("properties").size());

		JsonNode timeOk = timeOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, timeOk.path("schema").path("oneOf").size(), "两种成功形态 + session 失败");
		assertEquals(4, timeOk.path("examples").size());
		assertFalse(timeOp.path("responses").path("401").isMissingNode());
		assertFalse(timeOp.path("responses").path("500").isMissingNode());
		assertTrue(timeOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(timeOp.path("responses").path("422").isMissingNode(), "无独立 422 响应");
		assertTrue(timeOp.path("description").asText().contains("data 有两种形态"));
		assertTrue(timeOp.path("description").asText().contains("最后一片 end 可能超出营业结束时间"));
		assertFalse(timeOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}