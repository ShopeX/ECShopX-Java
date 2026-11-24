package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11195 / F-238 AC-001：库存规则写路径权限复核。 */
@ExtendWith(MockitoExtension.class)
class InventoryRuleAdminRequestGateTest {

	@Mock
	private CompanysActivationService companysActivationService;

	@Mock
	private InventoryRuleRoutePermissionService routePermissionService;

	@Mock
	private HttpServletRequest request;

	private InventoryRuleAdminRequestGate gate;

	@BeforeEach
	void setUp() {
		gate = new InventoryRuleAdminRequestGate(
				companysActivationService, routePermissionService, new ObjectMapper());
	}

	@Test
	@DisplayName("未登录拒绝保存全局规则")
	void saveGlobal_notLoggedIn_unauthorized() {
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(null);

		assertThrows(UnauthorizedException.class, () -> gate.assertCanSaveGlobal(request));
	}

	@Test
	@DisplayName("无 company_id 拒绝保存")
	void saveGlobal_noCompany_forbidden() {
		Map<String, Object> user = new HashMap<>();
		user.put("operator_type", "admin");
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);

		assertThrows(ForbiddenException.class, () -> gate.assertCanSaveGlobal(request));
	}

	@Test
	@DisplayName("admin 超管开关关闭时放行全局保存")
	void saveGlobal_admin_ok() {
		Map<String, Object> user = adminUser(100L);
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);
		doNothing().when(companysActivationService).assertShopOperatorCompanyActive(100L);
		doNothing().when(routePermissionService).assertRouteAllowed(anyMap(), eq("goods.inventory.rule.global.save"));

		assertDoesNotThrow(() -> gate.assertCanSaveGlobal(request));
		verify(routePermissionService).assertRouteAllowed(anyMap(), eq("goods.inventory.rule.global.save"));
	}

	@Test
	@DisplayName("门店运营写覆盖规则时门店不在权限范围则拒绝")
	void saveOverride_distributorOutOfScope_forbidden() {
		Map<String, Object> user = new HashMap<>();
		user.put("operator_type", "distributor");
		user.put("company_id", 100L);
		user.put("distributor_id", 11L);
		user.put("distributor_ids", List.of(Map.of("distributor_id", 11L)));
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);
		doNothing().when(companysActivationService).assertShopOperatorCompanyActive(100L);
		doNothing()
				.when(routePermissionService)
				.assertRouteAllowed(anyMap(), eq("goods.inventory.rule.override.save"));

		Map<String, Object> body = new HashMap<>();
		body.put("distributor_ids", List.of(99L));

		assertThrows(ForbiddenException.class, () -> gate.assertCanSaveOverride(request, body));
		verify(companysActivationService).assertShopOperatorCompanyActive(100L);
	}

	@Test
	@DisplayName("门店运营写覆盖规则时门店在范围内放行")
	void saveOverride_distributorInScope_ok() {
		Map<String, Object> user = new HashMap<>();
		user.put("operator_type", "distributor");
		user.put("company_id", 100L);
		user.put("distributor_id", 11L);
		user.put("distributor_ids", List.of(Map.of("distributor_id", 11L)));
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);
		doNothing().when(companysActivationService).assertShopOperatorCompanyActive(100L);
		doNothing()
				.when(routePermissionService)
				.assertRouteAllowed(anyMap(), eq("goods.inventory.rule.override.save"));

		Map<String, Object> body = new HashMap<>();
		body.put("distributor_ids", List.of(11L));

		assertDoesNotThrow(() -> gate.assertCanSaveOverride(request, body));
	}

	@Test
	@DisplayName("staff 的 distributor_ids 为 JWT JSON 字符串时跨店拒绝")
	void saveOverride_staffDistributorIdsJsonString_outOfScope_forbidden() {
		Map<String, Object> user = new HashMap<>();
		user.put("operator_type", "staff");
		user.put("company_id", 100L);
		user.put("distributor_ids", "[{\"distributor_id\":10010,\"name\":\"店A\"}]");
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);
		doNothing().when(companysActivationService).assertShopOperatorCompanyActive(100L);
		doNothing()
				.when(routePermissionService)
				.assertRouteAllowed(anyMap(), eq("goods.inventory.rule.override.save"));

		Map<String, Object> body = new HashMap<>();
		body.put("distributor_ids", List.of(10004L));

		ForbiddenException ex =
				assertThrows(ForbiddenException.class, () -> gate.assertCanSaveOverride(request, body));
		assertTrue(ex.getMessage().contains("您没有权限管理此店铺"));
	}

	@Test
	@DisplayName("路由权限拒绝时不写规则")
	void saveGlobal_routeDenied_forbidden() {
		Map<String, Object> user = adminUser(100L);
		when(request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA)).thenReturn(user);
		doThrow(new ForbiddenException("您没有此操作的权限"))
				.when(routePermissionService)
				.assertRouteAllowed(anyMap(), eq("goods.inventory.rule.global.save"));

		assertThrows(ForbiddenException.class, () -> gate.assertCanSaveGlobal(request));
		verify(routePermissionService).assertRouteAllowed(anyMap(), eq("goods.inventory.rule.global.save"));
		verify(companysActivationService, never()).assertShopOperatorCompanyActive(anyLong());
	}

	private static Map<String, Object> adminUser(long companyId) {
		Map<String, Object> user = new HashMap<>();
		user.put("operator_type", "admin");
		user.put("company_id", companyId);
		return user;
	}
}
