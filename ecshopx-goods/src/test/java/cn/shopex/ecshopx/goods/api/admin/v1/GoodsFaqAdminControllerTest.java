package cn.shopex.ecshopx.goods.api.admin.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqAdminService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class GoodsFaqAdminControllerTest {

	@Mock
	private GoodsFaqAdminService faqAdminService;

	private GoodsFaqAdminController controller;

	@BeforeEach
	void setUp() {
		controller = new GoodsFaqAdminController(faqAdminService);
	}

	@Test
	void list_forwardsFiltersWithPageSize() {
		MockHttpServletRequest request = authedRequest(10L);
		when(faqAdminService.list(10L, "咖啡", "滤杯", 1001L, List.of(1003L, 1001L), 1, 2, 15))
				.thenReturn(Map.of("list", List.of(), "total", 0L, "page", 2, "pageSize", 15));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controller.list(request, "咖啡", "滤杯", 1001L, "1003, 1001", 1, 2, 15);

		assertEquals(200, resp.getBody().getCode());
		verify(faqAdminService).list(10L, "咖啡", "滤杯", 1001L, List.of(1003L, 1001L), 1, 2, 15);
	}

	@Test
	void list_rejectsNonNumericFaqIds() {
		MockHttpServletRequest request = authedRequest(10L);
		assertThrows(
				BadRequestException.class,
				() -> controller.list(request, null, null, null, "abc", null, 1, 10));
	}

	@Test
	void create_parsesGoodsIdsArrayAndCsv() {
		MockHttpServletRequest request = authedRequest(10L);
		when(faqAdminService.create(10L, "问题", "回答", List.of(101L, 102L)))
				.thenReturn(Map.of("id", 1L, "status", 0));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controller.create(
						request, Map.of("question", "问题", "answer", "回答", "goods_ids", "101, 102"));

		assertEquals(1L, resp.getBody().getData().get("id"));
		verify(faqAdminService).create(10L, "问题", "回答", List.of(101L, 102L));
	}

	@Test
	void updateStatus_parsesIntegerStatus() {
		MockHttpServletRequest request = authedRequest(10L);
		when(faqAdminService.updateStatus(10L, 5L, 1)).thenReturn(Map.of("id", 5L, "status", 1));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controller.updateStatus(request, 5L, Map.of("status", "1"));

		assertEquals(1, resp.getBody().getData().get("status"));
		verify(faqAdminService).updateStatus(10L, 5L, 1);
	}

	@Test
	void updateStatus_rejectsNonNumericStatus() {
		MockHttpServletRequest request = authedRequest(10L);
		assertThrows(
				BadRequestException.class,
				() -> controller.updateStatus(request, 5L, Map.of("status", "abc")));
	}

	@Test
	void detail_throwsUnauthorizedWhenJwtMissing() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		assertThrows(UnauthorizedException.class, () -> controller.detail(request, 1L));
	}

	private static MockHttpServletRequest authedRequest(long companyId) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA, Map.of("company_id", companyId));
		return request;
	}
}
