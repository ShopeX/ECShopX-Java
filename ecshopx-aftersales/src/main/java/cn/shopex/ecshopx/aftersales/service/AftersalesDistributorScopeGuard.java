/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.aftersales.service;

import cn.shopex.ecshopx.common.exception.ForbiddenException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.util.StringUtils;

/**
 * Ensures aftersales write paths stay within the operator JWT shop scope.
 */
public final class AftersalesDistributorScopeGuard {

	private AftersalesDistributorScopeGuard() {}

	public static void assertAftersalesDistributorAllowed(
			Long aftersalesDistributorId, Map<String, Object> jwtMap) {
		assertAftersalesOperatorAllowed(aftersalesDistributorId, null, jwtMap);
	}

	/**
	 * Shop-scoped operators are limited by JWT distributor scope; supplier operators must match
	 * {@code aftersalesSupplierId}.
	 */
	public static void assertAftersalesOperatorAllowed(
			Long aftersalesDistributorId, Integer aftersalesSupplierId, Map<String, Object> jwtMap) {
		if (jwtMap == null || jwtMap.isEmpty()) {
			throw new ForbiddenException("店铺权限不足");
		}
		if (isAdmin(jwtMap.get("operator_type"))) {
			return;
		}
		if (isSupplier(jwtMap.get("operator_type"))) {
			long operatorSupplierId = parseNonNegativeLong(jwtMap.get("operator_id"));
			int rowSupplierId = aftersalesSupplierId == null ? 0 : aftersalesSupplierId;
			if (rowSupplierId <= 0 || operatorSupplierId != rowSupplierId) {
				throw new ForbiddenException("无权操作该售后单");
			}
			return;
		}
		Set<Long> allowed = collectAllowedDistributorIds(jwtMap);
		if (allowed.isEmpty()) {
			return;
		}
		long target = aftersalesDistributorId == null ? 0L : aftersalesDistributorId;
		if (!allowed.contains(target)) {
			throw new ForbiddenException("店铺权限不足");
		}
	}

	private static boolean isSupplier(Object operatorTypeRaw) {
		if (operatorTypeRaw == null) {
			return false;
		}
		return "supplier".equalsIgnoreCase(String.valueOf(operatorTypeRaw).trim());
	}

	private static long parseNonNegativeLong(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static boolean isAdmin(Object operatorTypeRaw) {
		if (operatorTypeRaw == null) {
			return false;
		}
		return "admin".equalsIgnoreCase(String.valueOf(operatorTypeRaw).trim());
	}

	private static Set<Long> collectAllowedDistributorIds(Map<String, Object> jwtMap) {
		Set<Long> allowed = new HashSet<>();
		Long jwtShop = parsePositiveLong(jwtMap.get("distributor_id"));
		if (jwtShop != null) {
			allowed.add(jwtShop);
		}
		Object raw = jwtMap.get("distributor_ids");
		if (raw instanceof Iterable<?> iterable) {
			for (Object element : iterable) {
				Long id = extractIdFromDistributorIdsEntry(element);
				if (id != null) {
					allowed.add(id);
				}
			}
		}
		return allowed;
	}

	private static Long extractIdFromDistributorIdsEntry(Object element) {
		if (element == null) {
			return null;
		}
		if (element instanceof Number || element instanceof String) {
			return parsePositiveLong(element);
		}
		if (element instanceof Map<?, ?> m) {
			Long fromDistributorId = parsePositiveLong(m.get("distributor_id"));
			if (fromDistributorId != null) {
				return fromDistributorId;
			}
			return parsePositiveLong(m.get("shop_id"));
		}
		return parsePositiveLong(element);
	}

	private static Long parsePositiveLong(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0L ? v : null;
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return null;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
