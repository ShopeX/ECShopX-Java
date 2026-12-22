package cn.shopex.ecshopx.goods.api.front.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqFrontService;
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
class GoodsFaqFrontControllerTest {

	@Mock
	private GoodsFaqFrontService faqFrontService;

	private GoodsFaqFrontController controller;

	@BeforeEach
	void setUp() {
		controller = new GoodsFaqFrontController(faqFrontService);
	}

	@Test
	void list_parsesFaqIdsCsvAndForwards() {
		MockHttpServletRequest request = frontRequest(10L);
		when(faqFrontService.listForFront(10L, 50L, null, List.of(1003L, 1001L)))
				.thenReturn(Map.of("goods_id", 50L, "list", List.of(), "total", 0));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controller.list(request, 50L, null, "1003, 1001");

		assertEquals(200, resp.getBody().getCode());
		verify(faqFrontService).listForFront(10L, 50L, null, List.of(1003L, 1001L));
	}

	@Test
	void list_emptyFaqIdsForwardsEmptyList() {
		MockHttpServletRequest request = frontRequest(10L);
		when(faqFrontService.listForFront(10L, 50L, null, List.of()))
				.thenReturn(Map.of("goods_id", 50L, "list", List.of(), "total", 0));

		controller.list(request, 50L, null, null);

		verify(faqFrontService).listForFront(10L, 50L, null, List.of());
	}

	@Test
	void list_rejectsNonNumericFaqIds() {
		MockHttpServletRequest request = frontRequest(10L);
		assertThrows(BadRequestException.class, () -> controller.list(request, 50L, null, "abc"));
	}

	@Test
	void list_throwsUnauthorizedWhenCompanyMissing() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		assertThrows(UnauthorizedException.class, () -> controller.list(request, 50L, null, "1001"));
	}

	private static MockHttpServletRequest frontRequest(long companyId) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setAttribute(H5FrontAuthAttributes.H5_COMPANY_ID, companyId);
		return request;
	}
}
