package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.shuyun.api.callback.v1.ShuyunOfflineBenefitCallbackController;
import cn.shopex.ecshopx.shuyun.auth.InboundSignedCallbackPreparer;
import cn.shopex.ecshopx.shuyun.service.openplatform.OfflineBenefitCallbackService;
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
 * ECX-11429 数云线下权益批量发放回调（POST .../offline-benefit/batch-send）：live 默认 /v3/api-docs 校验
 * 签名参数、7 键请求体、200 整数 code + batchId 回显、400/403 两键信封与 422 三键信封。
 */
@SpringBootTest(
		classes = ShuyunOfflineBenefitBatchSendSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShuyunOfflineBenefitBatchSendSpecTest {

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
		ShuyunOfflineBenefitCallbackController shuyunOfflineBenefitCallbackV1() {
			return new ShuyunOfflineBenefitCallbackController(
					Mockito.mock(InboundSignedCallbackPreparer.class),
					Mockito.mock(OfflineBenefitCallbackService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shuyunOfflineBenefitBatchSendOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths")
						.path("/api/v1/shuyun/open-platform/callback/offline-benefit/batch-send")
						.path("post");
		assertFalse(op.isMissingNode(), "批量发放回调 POST operation 应存在");
		assertTrue(
				op.path("operationId").asText()
						.startsWith("shuyun.open-platform.callback.offline-benefit.batch-send"));
		assertEquals("数云线下权益批量发放回调", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("数云-线下权益回调"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			if ("query".equals(p.path("in").asText())) {
				query.add(p.path("name").asText());
			} else if ("header".equals(p.path("in").asText())) {
				header.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("appId", "sign", "callBackTime"), query);
		assertEquals(Set.of("SY-Request-Sign", "SY-Request-Time"), header);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("ShuyunOfflineBenefitBatchSendBody").path("properties");
		assertEquals(
				Set.of("appId", "platCode", "limitShops", "requestId", "benefitId", "customerList", "sendRemark"),
				fieldNames(body));
		assertEquals("array", body.path("customerList").path("type").asText());
		assertTrue(body.path("customerList").path("description").asText().contains("1..1000"));
		assertTrue(body.path("requestId").path("description").asText().contains("幂等键"));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(
				ok.path("schema").path("$ref").asText()
						.endsWith("ShuyunOfflineBenefitBatchSendSuccessEnvelope"));
		assertEquals(2, ok.path("examples").size());
		JsonNode success = schemas.path("ShuyunOfflineBenefitBatchSendSuccessEnvelope").path("properties");
		assertEquals(Set.of("code", "message", "data"), fieldNames(success));
		assertEquals("integer", success.path("code").path("type").asText(), "线下权益 code 为整数");
		assertEquals(2, success.path("message").path("enum").size());
		assertEquals(
				Set.of("batchId"),
				fieldNames(schemas.path("ShuyunOfflineBenefitBatchSendData").path("properties")));

		JsonNode prepareFail = schemas.path("ShuyunOfflineBenefitPrepareFailEnvelope").path("properties");
		assertEquals(Set.of("code", "msg"), fieldNames(prepareFail), "前置失败信封无 data");
		assertEquals(10, prepareFail.path("msg").path("enum").size());
		assertFalse(op.path("responses").path("400").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertEquals(
				3,
				op.path("responses").path("403").path("content").path("application/json")
						.path("examples").size());

		JsonNode bizFail = schemas.path("ShuyunOfflineBenefitBatchSendBizFailEnvelope").path("properties");
		assertEquals(Set.of("code", "message", "data"), fieldNames(bizFail));
		assertEquals(8, bizFail.path("message").path("enum").size());
		assertFalse(op.path("responses").path("422").isMissingNode());
		assertTrue(op.path("description").asText().contains("benefitId 影子反查"));
		assertTrue(op.path("description").asText().contains("资格校验在防重放之后"));
		assertTrue(op.path("description").asText().contains("异步线程池执行发放"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		JsonNode alias =
				root.path("paths")
						.path("/api/v1/third/shuyun/open-platform/callback/offline-benefit/batch-send")
						.path("post");
		assertFalse(alias.isMissingNode(), "third 别名路径应同样出现在规格中");
		assertEquals(op.path("summary").asText(), alias.path("summary").asText());
		assertEquals(op.path("description").asText(), alias.path("description").asText());
		assertEquals(op.path("tags").toString(), alias.path("tags").toString());
		assertEquals(op.path("parameters").toString(), alias.path("parameters").toString(), "签名参数一致");
		assertEquals(
				op.path("requestBody").path("content").toString(),
				alias.path("requestBody").path("content").toString(),
				"请求体契约一致");
		assertEquals(op.path("responses").toString(), alias.path("responses").toString(), "四态应答一致");
		String batchBaseId = "shuyun.open-platform.callback.offline-benefit.batch-send";
		assertEquals(
				Set.of(batchBaseId, batchBaseId + "_1"),
				Set.of(op.path("operationId").asText(), alias.path("operationId").asText()),
				"同方法两路径：其中一个 operationId 带 _1 后缀");
		assertFalse(alias.toString().contains("additionalProp"));

		// 同控制器的权益创建（2076）：benefitId 由本地券模板反查，422 的 data 为空对象
		JsonNode crOp =
				root.path("paths").path("/api/v1/shuyun/open-platform/callback/offline-benefit/create").path("post");
		assertFalse(crOp.isMissingNode(), "权益创建回调 POST operation 应存在");
		assertEquals("数云线下权益创建回调", crOp.path("summary").asText());
		assertEquals(5, crOp.path("parameters").size());

		JsonNode crBody = schemas.path("ShuyunOfflineBenefitCreateBody").path("properties");
		assertEquals(16, crBody.size(), "appId/platCode + benefitName/4 时间/clientId + 8 个 blob 键");
		assertTrue(crBody.has("conditionGroup") && crBody.has("limitExchangeNum"));
		assertFalse(crBody.has("benefitId"), "benefitId 由本地 card_id 决定，不是入参");
		assertTrue(crBody.path("benefitName").path("description").asText().contains("kq_status=0"));
		assertTrue(crBody.path("startTime").path("description").asText().contains("yyyy-MM-dd HH:mm:ss"));

		JsonNode crSuccess = schemas.path("ShuyunOfflineBenefitCreateSuccessEnvelope").path("properties");
		assertEquals(Set.of("code", "message", "data"), fieldNames(crSuccess));
		assertEquals(
				Set.of("benefitId"),
				fieldNames(schemas.path("ShuyunOfflineBenefitCreateData").path("properties")));
		JsonNode crOk = crOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(1, crOk.path("examples").size());

		JsonNode crBiz = schemas.path("ShuyunOfflineBenefitCreateBizFailEnvelope").path("properties");
		assertEquals(Set.of("code", "message", "data"), fieldNames(crBiz));
		assertEquals(6, crBiz.path("message").path("enum").size());
		assertEquals(
				0,
				schemas.path("ShuyunOfflineBenefitCreateBizFailData").path("properties").size(),
				"创建失败 data 为空对象");
		assertFalse(crOp.path("responses").path("400").isMissingNode());
		assertFalse(crOp.path("responses").path("403").isMissingNode());
		assertFalse(crOp.path("responses").path("422").isMissingNode());
		assertEquals(
				3,
				crOp.path("responses").path("422").path("content").path("application/json")
						.path("examples").size());
		assertTrue(crOp.path("description").asText().contains("benefitId = 本地 card_id"));
		assertTrue(crOp.path("description").asText().contains("幂等 upsert"));
		assertFalse(crOp.toString().contains("additionalProp"));

		// 权益创建的 third 别名（2081）：同方法，契约逐面一致
		JsonNode crAlias =
				root.path("paths")
						.path("/api/v1/third/shuyun/open-platform/callback/offline-benefit/create")
						.path("post");
		assertFalse(crAlias.isMissingNode(), "权益创建 third 别名路径应存在");
		assertEquals(crOp.path("summary").asText(), crAlias.path("summary").asText());
		assertEquals(crOp.path("description").asText(), crAlias.path("description").asText());
		assertEquals(crOp.path("parameters").toString(), crAlias.path("parameters").toString());
		assertEquals(
				crOp.path("requestBody").path("content").toString(),
				crAlias.path("requestBody").path("content").toString());
		assertEquals(crOp.path("responses").toString(), crAlias.path("responses").toString());
		String createBaseId = "shuyun.open-platform.callback.offline-benefit.create";
		assertEquals(
				Set.of(createBaseId, createBaseId + "_1"),
				Set.of(crOp.path("operationId").asText(), crAlias.path("operationId").asText()));
		assertFalse(crAlias.toString().contains("additionalProp"));

		// 同控制器的单笔发放（2077）：同步发放，code 10000/10001/50001 均 HTTP 200
		JsonNode ssOp =
				root.path("paths").path("/api/v1/shuyun/open-platform/callback/offline-benefit/single-send").path("post");
		assertFalse(ssOp.isMissingNode(), "单笔发放回调 POST operation 应存在");
		assertEquals("数云线下权益单笔发放回调", ssOp.path("summary").asText());
		assertEquals(5, ssOp.path("parameters").size());

		JsonNode ssBody = schemas.path("ShuyunOfflineBenefitSingleSendBody").path("properties");
		assertEquals(
				Set.of("appId", "platCode", "limitShops", "requestId", "benefitId", "customerId", "sendRemark"),
				fieldNames(ssBody));
		assertFalse(ssBody.has("customerList"), "单笔用标量 customerId");
		assertTrue(ssBody.path("customerId").path("description").asText().contains("标量"));

		JsonNode ssSuccess = schemas.path("ShuyunOfflineBenefitSingleSendSuccessEnvelope").path("properties");
		assertEquals(Set.of("code", "message", "data"), fieldNames(ssSuccess));
		assertEquals(3, ssSuccess.path("code").path("enum").size(), "10000/10001/50001");
		assertEquals(
				Set.of("batchId", "benefitCode"),
				fieldNames(schemas.path("ShuyunOfflineBenefitSingleSendData").path("properties")));
		JsonNode ssOk = ssOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, ssOk.path("examples").size());

		JsonNode ssBiz = schemas.path("ShuyunOfflineBenefitSingleSendBizFailEnvelope").path("properties");
		assertEquals(4, ssBiz.path("message").path("enum").size());
		assertEquals(
				Set.of("batchId", "benefitCode"),
				fieldNames(schemas.path("ShuyunOfflineBenefitSingleSendBizFailData").path("properties")));
		assertFalse(ssOp.path("responses").path("400").isMissingNode());
		assertFalse(ssOp.path("responses").path("403").isMissingNode());
		assertFalse(ssOp.path("responses").path("422").isMissingNode());
		assertTrue(ssOp.path("description").asText().contains("发放同步执行"));
		assertTrue(ssOp.path("description").asText().contains("50001（发券失败也返回 200）"));
		assertFalse(ssOp.toString().contains("additionalProp"));

		// 单笔发放的 third 别名（2082）：同方法，契约逐面一致
		JsonNode ssAlias =
				root.path("paths")
						.path("/api/v1/third/shuyun/open-platform/callback/offline-benefit/single-send")
						.path("post");
		assertFalse(ssAlias.isMissingNode(), "单笔发放 third 别名路径应存在");
		assertEquals(ssOp.path("summary").asText(), ssAlias.path("summary").asText());
		assertEquals(ssOp.path("description").asText(), ssAlias.path("description").asText());
		assertEquals(ssOp.path("parameters").toString(), ssAlias.path("parameters").toString());
		assertEquals(
				ssOp.path("requestBody").path("content").toString(),
				ssAlias.path("requestBody").path("content").toString());
		assertEquals(ssOp.path("responses").toString(), ssAlias.path("responses").toString());
		String singleBaseId = "shuyun.open-platform.callback.offline-benefit.single-send";
		assertEquals(
				Set.of(singleBaseId, singleBaseId + "_1"),
				Set.of(ssOp.path("operationId").asText(), ssAlias.path("operationId").asText()));
		assertFalse(ssAlias.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}