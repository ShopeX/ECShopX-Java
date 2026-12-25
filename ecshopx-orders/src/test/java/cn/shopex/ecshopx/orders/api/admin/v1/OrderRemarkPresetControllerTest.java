package cn.shopex.ecshopx.orders.api.admin.v1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.orders.service.remarkpreset.OrderRemarkPresetAdminService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class OrderRemarkPresetControllerTest {

	@Mock
	private OrderRemarkPresetAdminService service;

	private LangueProperties langueProperties;
	private OrderRemarkPresetController controller;

	@BeforeEach
	void setUp() {
		langueProperties = new LangueProperties();
		controller = new OrderRemarkPresetController(service, langueProperties);
	}

	private static MockHttpServletRequest authRequest(long companyId) {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setAttribute(
				OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA, Map.of("company_id", companyId));
		return req;
	}

	@Test
	void listAndOptionsDelegateWithCompanyIdAndLang() {
		MockHttpServletRequest req = authRequest(88L);
		when(service.list(88L, "送货", 2, 10, "zh-CN"))
				.thenReturn(Map.of("list", List.of(), "total_count", 0));

		ApiResult<Map<String, Object>> res = controller.list("送货", 2, 10, req);
		assertThat(res.getData()).containsEntry("total_count", 0);
		verify(service).list(88L, "送货", 2, 10, "zh-CN");

		when(service.options(88L, "zh-CN")).thenReturn(List.of(Map.of("id", 1L, "content", "工作日送货", "sort", 1)));
		ApiResult<List<Map<String, Object>>> opts = controller.options(req);
		assertThat(opts.getData()).hasSize(1);
	}

	@Test
	void createUpdateDeleteMoveDelegateCorrectly() {
		MockHttpServletRequest req = authRequest(88L);
		when(service.create(88L, "工作日送货", "zh-CN")).thenReturn(Map.of("id", 1L));
		assertThat(controller.create(Map.of("content", "工作日送货"), req).getData())
				.containsEntry("id", 1L);

		when(service.update(88L, 1L, "新内容", "zh-CN")).thenReturn(Map.of("id", 1L, "content", "新内容"));
		assertThat(controller.update(1L, Map.of("content", "新内容"), req).getData())
				.containsEntry("content", "新内容");

		when(service.move(88L, 1L, "up")).thenReturn(Map.of("status", true));
		assertThat(controller.move(1L, Map.of("direction", "up"), req).getData())
				.containsEntry("status", true);

		when(service.delete(88L, 1L)).thenReturn(Map.of("status", true));
		assertThat(controller.delete(1L, req).getData()).containsEntry("status", true);
	}
}