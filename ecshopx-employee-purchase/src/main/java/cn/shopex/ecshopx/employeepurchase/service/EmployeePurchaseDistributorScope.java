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

package cn.shopex.ecshopx.employeepurchase.service;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.Map;

/** ECX-11686：企业内购店铺端 distributor 数据隔离。 */
public final class EmployeePurchaseDistributorScope {

	private EmployeePurchaseDistributorScope() {}

	public static boolean isDistributorOperator(Map<String, Object> operatorJwt) {
		return operatorJwt != null && "distributor".equals(stringOrEmpty(operatorJwt.get("operator_type")));
	}

	public static int readDistributorId(Map<String, Object> operatorJwt) {
		if (operatorJwt == null) {
			return 0;
		}
		Object v = operatorJwt.get("distributor_id");
		if (v == null) {
			return 0;
		}
		if (v instanceof Number n) {
			long lv = n.longValue();
			return lv > 0L && lv <= Integer.MAX_VALUE ? (int) lv : 0;
		}
		try {
			long lv = Long.parseLong(v.toString().trim());
			return lv > 0L && lv <= Integer.MAX_VALUE ? (int) lv : 0;
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	/**
	 * 店铺端必须已选中本店（distributor_id &gt; 0）；平台端返回 JWT 中的值（可为 0）。
	 */
	public static int requireShopIdForDistributor(Map<String, Object> operatorJwt) {
		int id = readDistributorId(operatorJwt);
		if (isDistributorOperator(operatorJwt) && id <= 0) {
			throw new BadRequestException("请先选择店铺");
		}
		return id;
	}

	/**
	 * 列表过滤：店铺端强制本店；未选店返回 null（调用方应直接空列表）。平台端按可选 query 过滤。
	 *
	 * @return 正整数本店/筛选店；店铺端未选店为 null；平台未传筛选也为 null（不加 distributor 条件）
	 */
	public static Integer resolveListDistributorId(Map<String, Object> operatorJwt, String distributorIdRaw) {
		if (isDistributorOperator(operatorJwt)) {
			int shopId = readDistributorId(operatorJwt);
			return shopId > 0 ? shopId : null;
		}
		if (distributorIdRaw == null || distributorIdRaw.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(distributorIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	/** 店铺端未选店时列表应为空（与 {@link #resolveListDistributorId} 的 null 配合）。 */
	public static boolean distributorListRequiresEmpty(Map<String, Object> operatorJwt) {
		return isDistributorOperator(operatorJwt) && readDistributorId(operatorJwt) <= 0;
	}

	public static void assertRowOwnedByDistributorShop(Integer rowDistributorId, Map<String, Object> operatorJwt) {
		if (!isDistributorOperator(operatorJwt)) {
			return;
		}
		int shopId = requireShopIdForDistributor(operatorJwt);
		int rowId = rowDistributorId == null ? 0 : rowDistributorId;
		if (rowId != shopId) {
			throw new ResourceException("未查询到数据");
		}
	}

	public static void assertRowOwnedByDistributorShop(Integer rowDistributorId, int authDistributorId, boolean distributorOperator) {
		if (!distributorOperator) {
			return;
		}
		if (authDistributorId <= 0) {
			throw new ResourceException("未查询到数据");
		}
		int rowId = rowDistributorId == null ? 0 : rowDistributorId;
		if (rowId != authDistributorId) {
			throw new ResourceException("未查询到数据");
		}
	}

	private static String stringOrEmpty(Object o) {
		return o == null ? "" : o.toString().trim();
	}
}
