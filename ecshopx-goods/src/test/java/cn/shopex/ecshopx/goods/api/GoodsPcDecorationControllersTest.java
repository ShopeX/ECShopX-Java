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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GoodsPcDecorationControllersTest {

	@Test
	void adminController_getAndSaveDecoration_passesCompanyAndDistributor() {
		GoodsPcDecorationAdminService adminService = mock(GoodsPcDecorationAdminService.class);
		GoodsPcDecorationAdminController controller = new GoodsPcDecorationAdminController(adminService);

		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA,
				Map.of("company_id", 1L, "operator_type", "admin"));

		when(adminService.getDecoration(1L, 1001L, 0L))
				.thenReturn(Map.of("goods_id", 1001L, "configured", true));
		ResponseEntity<ApiResult<Map<String, Object>>> getRes =
				controller.getDecoration(req, 1001L, null);
		assertThat(getRes.getBody()).isNotNull();
		assertThat(getRes.getBody().getData()).containsEntry("configured", true);

		Map<String, Object> saveBody =
				Map.of("is_enabled", 1, "version", 1, "widgets", List.of(Map.of("type", "faq")));
		when(adminService.saveDecoration(1L, 1001L, 0L, saveBody))
				.thenReturn(Map.of("goods_id", 1001L, "version", 2));
		ResponseEntity<ApiResult<Map<String, Object>>> saveRes =
				controller.saveDecoration(req, 1001L, null, saveBody);
		assertThat(saveRes.getBody()).isNotNull();
		assertThat(saveRes.getBody().getData()).containsEntry("version", 2);
		verify(adminService).saveDecoration(1L, 1001L, 0L, saveBody);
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
				.thenReturn(Map.of("enabled", true, "goods_id", 1001L, "widgets", List.of()));

		ResponseEntity<ApiResult<Map<String, Object>>> res =
				controller.getPcDecoration(req, "5001", null, 0L);
		assertThat(res.getBody()).isNotNull();
		assertThat(res.getBody().getData()).containsEntry("enabled", true);
	}
}
