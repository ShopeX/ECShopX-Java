package cn.shopex.ecshopx.goods.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.GoodsPcDecorationAdminController;
import cn.shopex.ecshopx.goods.api.front.v1.GoodsPcDecorationFrontController;
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationAdminService;
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationFrontService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GoodsPcDecorationControllersTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void adminController_getAndSaveDecoration_passesConfigOnly() throws Exception {
		GoodsPcDecorationAdminService adminService = mock(GoodsPcDecorationAdminService.class);
		GoodsPcDecorationAdminController controller = new GoodsPcDecorationAdminController(adminService);

		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA,
				Map.of("company_id", 1L, "operator_type", "admin"));

		String rawConfig = "[{\"name\":\"slider\",\"config\":{\"interval\":3000}}]";
		when(adminService.getDecoration(1L, 1001L, 0L))
				.thenReturn(Map.of("goods_id", 1001L, "configured", true, "config", rawConfig));
		ResponseEntity<ApiResult<Map<String, Object>>> getRes =
				controller.getDecoration(req, 1001L, null);
		assertThat(getRes.getBody()).isNotNull();
		assertThat(getRes.getBody().getData()).containsEntry("config", rawConfig);

		JsonNode saveBody = objectMapper.readTree("{\"config\":\"[{\\\"name\\\":\\\"slider\\\"}]\"}");
		when(adminService.saveDecoration(1L, 1001L, 0L, saveBody))
				.thenReturn(Map.of("goods_id", 1001L, "version", 2, "config", "[{\"name\":\"slider\"}]"));
		ResponseEntity<ApiResult<Map<String, Object>>> saveRes =
				controller.saveDecoration(req, 1001L, null, saveBody);
		assertThat(saveRes.getBody()).isNotNull();
		assertThat(saveRes.getBody().getData()).containsEntry("version", 2);
		verify(adminService).saveDecoration(1L, 1001L, 0L, saveBody);

		when(adminService.getItemParamsPage(1L, 1001L, 5L, "材质", 2, 10, "zh-CN"))
				.thenReturn(
						Map.of(
								"total_count",
								1L,
								"list",
								List.of(
										Map.of(
												"attribute_id",
												101L,
												"attribute_name",
												"机身材质",
												"attribute_category_id",
												5L,
												"attribute_category_name",
												"基础参数",
												"attribute_value_id",
												201L,
												"attribute_value_name",
												"钛合金"))));
		ResponseEntity<ApiResult<Map<String, Object>>> paramsRes =
				controller.getGoodsParams(req, 1001L, 2, 10, 5L, "材质", "zh-CN");
		assertThat(paramsRes.getBody()).isNotNull();
		assertThat(paramsRes.getBody().getData()).containsEntry("total_count", 1L);
		verify(adminService).getItemParamsPage(1L, 1001L, 5L, "材质", 2, 10, "zh-CN");

		JsonNode compareBody =
				objectMapper.readTree("{\"goods_ids\":[1002],\"attribute_ids\":[101],\"country_code\":\"zh-CN\"}");
		when(adminService.compareItemParams(1L, compareBody))
				.thenReturn(Map.of("products", List.of(), "rows", List.of()));
		ResponseEntity<ApiResult<Map<String, Object>>> compareRes =
				controller.compareItemParams(req, compareBody);
		assertThat(compareRes.getBody()).isNotNull();
		assertThat(compareRes.getBody().getData()).containsKeys("products", "rows");
		verify(adminService).compareItemParams(1L, compareBody);
	}

	@Test
	void frontController_requiresCompanyIdAndDelegatesToService() {
		GoodsPcDecorationFrontService frontService = mock(GoodsPcDecorationFrontService.class);
		GoodsPcDecorationFrontController controller = new GoodsPcDecorationFrontController(frontService);

		MockHttpServletRequest unauthReq = new MockHttpServletRequest();
		assertThatThrownBy(() -> controller.getPcDecoration(unauthReq, "5001", null, 0L))
				.isInstanceOf(UnauthorizedException.class);

		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setAttribute(H5FrontAuthAttributes.H5_COMPANY_ID, 1L);
		when(frontService.getFrontDecoration(1L, "5001", null, 0L))
				.thenReturn(
						Map.of(
								"enabled",
								true,
								"goods_id",
								1001L,
								"config",
								List.of(Map.of("name", "slider"))));

		ResponseEntity<ApiResult<Map<String, Object>>> res =
				controller.getPcDecoration(req, "5001", null, 0L);
		assertThat(res.getBody()).isNotNull();
		assertThat(res.getBody().getData()).containsEntry("enabled", true);
	}
}
