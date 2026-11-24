package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存规则写路径权限复核（ECX-11195 / F-238 AC-001）：登录、路由、店铺激活、门店范围。
 */
@Service
public class InventoryRuleAdminRequestGate {

	private final CompanysActivationService companysActivationService;

	private final InventoryRuleRoutePermissionService routePermissionService;

	private final ObjectMapper objectMapper;

	public InventoryRuleAdminRequestGate(
			CompanysActivationService companysActivationService,
			InventoryRuleRoutePermissionService routePermissionService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.routePermissionService = routePermissionService;
		this.objectMapper = objectMapper;
	}

	public void assertCanSaveGlobal(HttpServletRequest request) {
		assertWrite(request, InventoryRuleRoutePermissionService.ROUTE_GLOBAL_SAVE, null);
	}

	public void assertCanSaveOverride(HttpServletRequest request, Map<String, Object> body) {
		assertWrite(request, InventoryRuleRoutePermissionService.ROUTE_OVERRIDE_SAVE, body);
	}

	public void assertCanDeleteOverride(HttpServletRequest request) {
		assertWrite(request, InventoryRuleRoutePermissionService.ROUTE_OVERRIDE_DELETE, null);
	}

	public void assertCanMigrate(HttpServletRequest request) {
		assertWrite(request, InventoryRuleRoutePermissionService.ROUTE_MIGRATE_RUN, null);
	}

	private void assertWrite(HttpServletRequest request, String routeAlias, Map<String, Object> body) {
		Map<String, Object> user = readUser(request);
		String operatorType = stringOrEmpty(user.get("operator_type"));
		if (!StringUtils.hasText(operatorType)) {
			throw new BadRequestException("operator_type 不能为空");
		}

		String source = stringOrEmpty(user.get("source"));
		if (!"salesperson_workwechat".equals(source)) {
			routePermissionService.assertRouteAllowed(user, routeAlias);
		}

		long companyId = toLong(user.get("company_id"));
		if (companyId <= 0L) {
			throw new ForbiddenException("未激活");
		}
		if (!"salesperson".equals(source)) {
			companysActivationService.assertShopOperatorCompanyActive(companyId);
		}

		if (body != null && InventoryRuleRoutePermissionService.ROUTE_OVERRIDE_SAVE.equals(routeAlias)) {
			assertDistributorScope(user, operatorType, body);
		}
	}

	private void assertDistributorScope(
			Map<String, Object> user, String operatorType, Map<String, Object> body) {
		Set<Long> targets = extractDistributorIds(body.get("distributor_ids"));
		if (targets.isEmpty()) {
			return;
		}
		List<Map<String, Object>> distributors = parseDistributors(user.get("distributor_ids"));
		if ("distributor".equals(operatorType)) {
			Set<Long> allowed = distributorIdSet(distributors);
			long selected = toLong(user.get("distributor_id"));
			for (Long target : targets) {
				if (selected > 0L && !target.equals(selected)) {
					throw new ForbiddenException("您没有权限管理此店铺");
				}
				if (!allowed.isEmpty() && !allowed.contains(target)) {
					throw new ForbiddenException("您没有权限管理此店铺");
				}
			}
			return;
		}
		if ("staff".equals(operatorType) && !distributors.isEmpty()) {
			Set<Long> allow = distributorIdSet(distributors);
			for (Long target : targets) {
				if (!allow.isEmpty() && !allow.contains(target)) {
					throw new ForbiddenException("您没有权限管理此店铺");
				}
			}
		}
	}

	private static Set<Long> extractDistributorIds(Object raw) {
		Set<Long> out = new HashSet<>();
		if (raw instanceof List<?> list) {
			for (Object o : list) {
				long id = toLong(o instanceof Map<?, ?> m ? m.get("distributor_id") : o);
				if (id > 0L) {
					out.add(id);
				}
			}
		}
		return out;
	}

	private static Set<Long> distributorIdSet(List<Map<String, Object>> distributors) {
		Set<Long> allowed = new HashSet<>();
		for (Map<String, Object> d : distributors) {
			long id = toLong(d.get("distributor_id"));
			if (id > 0L) {
				allowed.add(id);
			}
		}
		return allowed;
	}

	private List<Map<String, Object>> parseDistributors(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (raw instanceof List<?> list) {
			List<Map<String, Object>> out = new ArrayList<>();
			for (Object o : list) {
				if (o instanceof Map<?, ?> m) {
					Map<String, Object> row = new LinkedHashMap<>();
					for (Map.Entry<?, ?> e : m.entrySet()) {
						row.put(String.valueOf(e.getKey()), e.getValue());
					}
					out.add(row);
				} else if (o instanceof Number n) {
					Map<String, Object> row = new LinkedHashMap<>();
					row.put("distributor_id", n.longValue());
					out.add(row);
				}
			}
			return out;
		}
		// JWT claim 常为 JSON 字符串（与 DistributorItemsListRequestGate 对齐）
		if (raw instanceof String s && StringUtils.hasText(s)) {
			try {
				JsonNode arr = objectMapper.readTree(s);
				if (!arr.isArray()) {
					return List.of();
				}
				List<Map<String, Object>> out = new ArrayList<>();
				for (JsonNode n : arr) {
					if (n.isObject()) {
						Map<String, Object> row = new LinkedHashMap<>();
						n.fields()
								.forEachRemaining(
										e -> row.put(e.getKey(), objectMapper.convertValue(e.getValue(), Object.class)));
						out.add(row);
					} else if (n.isNumber()) {
						Map<String, Object> row = new LinkedHashMap<>();
						row.put("distributor_id", n.longValue());
						out.add(row);
					}
				}
				return out;
			} catch (Exception e) {
				return List.of();
			}
		}
		return List.of();
	}

	private static Map<String, Object> readUser(HttpServletRequest request) {
		Object userRaw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(userRaw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ((Map<?, ?>) userRaw).entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		return user;
	}

	private static long toLong(Object o) {
		if (o instanceof Number n) {
			return n.longValue();
		}
		if (o == null) {
			return 0L;
		}
		try {
			return Long.parseLong(o.toString());
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static String stringOrEmpty(Object o) {
		return o == null ? "" : o.toString().trim();
	}
}
