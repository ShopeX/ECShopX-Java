package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMemberBenefitsToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback benefits;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(props, RestClient.builder());
		UserWhoamiAuthGate gate =
				new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), client, MAPPER);
		benefits = UserMemberTools.memberBenefitsCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void returnsNeedAuthWithoutBearer() throws Exception {
		JsonNode body = MAPPER.readTree(benefits.call("{}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void returnsGradeAndActiveBenefits() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{\
						"user_id":88,\
						"grade_id":3,\
						"gradeInfo":{"grade_id":3,"grade_name":"金卡","privileges":{"discount":90,"free_shipping":true},"description":"金卡权益"},\
						"vipgrade":{"is_vip":true,"is_open":true,"grade_name":"年卡","discount":85,"end_time":"2099-12-31 23:59:59","valid":true}\
						}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(benefits.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(true, body.path("is_member").asBoolean());
		assertEquals("金卡", body.path("grade").path("grade_name").asText());
		assertTrue(body.path("benefits").isArray());
		assertTrue(body.path("benefits").size() >= 1);
		boolean anyAvailable = false;
		for (JsonNode b : body.path("benefits")) {
			if (b.path("available").asBoolean()) {
				anyAvailable = true;
			}
		}
		assertTrue(anyAvailable);

		RecordedRequest req = server.takeRequest();
		assertEquals("/api/v1/h5app/wxapp/member", req.getPath());
		assertEquals("Bearer mem.jwt", req.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void expiredVipIsNotMarkedAvailable() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{\
						"user_id":88,\
						"grade_id":1,\
						"gradeInfo":{"grade_id":1,"grade_name":"普通会员","privileges":{}},\
						"vipgrade":{"is_vip":false,"is_had_vip":true,"grade_name":"年卡","valid":false,"end_time":"2020-01-01 00:00:00"}\
						}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(benefits.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(true, body.path("is_member").asBoolean());
		for (JsonNode b : body.path("benefits")) {
			if ("vip".equals(b.path("type").asText()) || "vip_grade".equals(b.path("type").asText())) {
				assertFalse(b.path("available").asBoolean());
			}
		}
	}

	@Test
	void nestedMemberInfoGradeIsParsedLikeWxappMemberPayload() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{\
						"memberInfo":{\
						"user_id":278,\
						"mobile":"156******91",\
						"grade_id":28,\
						"gradeInfo":{"grade_id":28,"grade_name":"蓝钻会员","description":"等级优惠8折","privileges":{"discount":0,"discount_desc":"10"}}\
						},\
						"vipgrade":{"is_vip":false,"is_had_vip":true,"grade_name":"Pro","discount":10,"valid":false}\
						}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(benefits.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(true, body.path("is_member").asBoolean());
		assertEquals(28, body.path("grade").path("grade_id").asInt());
		assertEquals("蓝钻会员", body.path("grade").path("grade_name").asText());
		assertEquals("等级优惠8折", body.path("grade").path("description").asText());

		boolean sawGradeBenefit = false;
		boolean sawExpiredVip = false;
		for (JsonNode b : body.path("benefits")) {
			if ("grade".equals(b.path("type").asText())) {
				sawGradeBenefit = true;
				assertEquals("蓝钻会员", b.path("name").asText());
				assertTrue(b.path("available").asBoolean());
			}
			if ("vip_grade".equals(b.path("type").asText())) {
				sawExpiredVip = true;
				assertEquals("Pro", b.path("name").asText());
				assertFalse(b.path("available").asBoolean());
			}
		}
		assertTrue(sawGradeBenefit);
		assertTrue(sawExpiredVip);
	}

	@Test
	void missingMemberPayloadIsNotFabricatedAsMember() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(benefits.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(false, body.path("is_member").asBoolean());
		assertEquals(0, body.path("benefits").size());
		assertTrue(body.path("message").asText().length() > 0);
	}
}
