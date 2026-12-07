package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.wechat.api.front.v1.QrcodeController;
import cn.shopex.ecshopx.wechat.service.PcLoginQrcodeService;
import cn.shopex.ecshopx.wechat.service.PcQrcodeService;
import cn.shopex.ecshopx.wechat.service.WxappLegacyQrcodePngService;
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
 * ECX-11429 PC 登录二维码（GET /api/v1/h5app/wxapp/pcloginqrcode）：live /v3/api-docs/front 校验
 * @FrontNoAuth → security=[]、**裸 {data:{base64Image,access_token}}**、
 * 微信失败为嵌入 422、company 三源缺失为真实 401、Redis/微信写副作用已声明。
 */
@SpringBootTest(
		classes = WechatFrontPcLoginQrcodeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFrontPcLoginQrcodeSpecTest {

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
		QrcodeController wechatFrontV1Qrcode() {
			return new QrcodeController(
					Mockito.mock(PcLoginQrcodeService.class),
					Mockito.mock(PcQrcodeService.class),
					Mockito.mock(WxappLegacyQrcodePngService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatFrontPcLoginQrcodeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/pcloginqrcode").path("get");
		assertFalse(op.isMissingNode(), "PC 登录二维码 GET operation 应存在");
		assertEquals("h5app.wxapp.pcloginqrcode", op.path("operationId").asText());
		assertEquals("PC登录二维码", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-小程序码"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		assertEquals(1, op.path("parameters").size());
		JsonNode cid = op.path("parameters").get(0);
		assertEquals("company_id", cid.path("name").asText());
		assertEquals("query", cid.path("in").asText());
		assertFalse(cid.path("required").asBoolean());

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontPcLoginQrcodeBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode data = schemas.path("WechatFrontPcLoginQrcodeData").path("properties");
		assertEquals(Set.of("base64Image", "access_token"), fieldNames(data));
		assertTrue(data.path("base64Image").path("description").asText().contains("data:image/jpg;base64,"));
		JsonNode fail = schemas.path("WechatFrontPcLoginQrcodeFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(fail));
		assertEquals(7, fail.path("message").path("enum").size());
		assertTrue(fail.path("message").path("description").asText().contains("errmsg"));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(3, ok.path("examples").size());
		assertTrue(op.path("responses").path("400").isMissingNode(), "本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("getwxacodeunlimit"), "须写明外部微信调用");
		assertTrue(op.path("description").asText().contains("member:oauth:login:"), "须写明 Redis 写副作用");
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的 PC 二维码（2039）：page 选择规则 + 未绑定 400/400001
		JsonNode pqOp = root.path("paths").path("/api/v1/h5app/wxapp/pcqrcode").path("get");
		assertFalse(pqOp.isMissingNode(), "PC 二维码 GET operation 应存在");
		assertEquals("h5app.wxapp.pcqrcode", pqOp.path("operationId").asText());
		assertEquals("PC二维码", pqOp.path("summary").asText());
		assertEquals(0, pqOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(pqOp.path("requestBody").isMissingNode());

		Set<String> pqQuery = new LinkedHashSet<>();
		for (JsonNode p : pqOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			pqQuery.add(p.path("name").asText());
			if ("pages".equals(p.path("name").asText())) {
				assertTrue(p.path("description").asText().contains("非 null 即原样使用"));
			}
		}
		assertEquals(Set.of("id", "uid", "dtid", "pages", "company_id"), pqQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontPcQrcodeBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				Set.of("base64Image"),
				fieldNames(schemas.path("WechatFrontPcQrcodeData").path("properties")));
		JsonNode pqFail = schemas.path("WechatFrontPcQrcodeFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(pqFail));
		assertEquals(8, pqFail.path("message").path("enum").size());
		assertEquals(400001, pqFail.path("code").path("example").asInt());
		assertEquals(2, pqFail.path("status_code").path("enum").size());

		JsonNode pqOk = pqOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, pqOk.path("schema").path("oneOf").size());
		assertEquals(4, pqOk.path("examples").size());
		assertTrue(pqOp.path("responses").path("400").isMissingNode(), "未绑定为嵌入 400");
		assertTrue(pqOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(pqOp.path("responses").path("401").isMissingNode());
		assertFalse(pqOp.path("responses").path("500").isMissingNode());
		assertTrue(pqOp.path("description").asText().contains("pages/item/espier-detail"));
		assertFalse(pqOp.toString().contains("additionalProp"));

		// 同控制器的小程序码 PNG（2043）：image/png 二进制 + Redis share_id 写副作用
		JsonNode pngOp = root.path("paths")
				.path("/api/v1/h5app/wxapp/wechatAuth/wxapp/qrcode.png").path("get");
		assertFalse(pngOp.isMissingNode(), "小程序码 PNG GET operation 应存在");
		assertEquals("h5app.wxapp.wechatauth.qrcode.png", pngOp.path("operationId").asText());
		assertEquals("获取小程序码PNG(H5路径兼容)", pngOp.path("summary").asText());
		assertEquals(0, pngOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(pngOp.path("requestBody").isMissingNode());

		Set<String> pngQuery = new LinkedHashSet<>();
		Set<String> pngRequired = new LinkedHashSet<>();
		for (JsonNode p : pngOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			pngQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				pngRequired.add(p.path("name").asText());
			}
			if ("distributor_id".equals(p.path("name").asText())) {
				assertTrue(p.path("description").asText().contains("改名为 dtid"));
			}
		}
		assertEquals(
				Set.of("company_id", "appid", "temp_name", "page", "id", "distributor_id", "dtid", "uid"),
				pngQuery);
		assertEquals(Set.of("company_id"), pngRequired);

		JsonNode pngOk = pngOp.path("responses").path("200").path("content");
		assertEquals(Set.of("image/png"), fieldNames(pngOk), "成功为 PNG 二进制");
		assertEquals("binary", pngOk.path("image/png").path("schema").path("format").asText());
		assertFalse(pngOp.path("responses").path("422").isMissingNode(), "失败形状以 422 条目呈现");
		assertTrue(pngOp.path("responses").path("422").path("description").asText()
				.contains("实际仍是 HTTP 200"), "须说明真实状态码");
		assertFalse(pngOp.path("responses").path("500").isMissingNode());
		assertTrue(pngOp.path("description").asText().contains("TTL 30 天"));
		assertTrue(pngOp.path("description").asText().contains("pages/goodsdetail"));
		assertFalse(pngOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}