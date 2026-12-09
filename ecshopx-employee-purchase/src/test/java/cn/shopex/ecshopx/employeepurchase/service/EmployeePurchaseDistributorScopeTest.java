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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** ECX-11686：店铺端 distributor 隔离公共边界。 */
class EmployeePurchaseDistributorScopeTest {

	@Test
	void distributorWithoutShop_requiresShopId_throws() {
		Map<String, Object> jwt = jwt("distributor", 0);
		assertThatThrownBy(() -> EmployeePurchaseDistributorScope.requireShopIdForDistributor(jwt))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("请先选择店铺");
	}

	@Test
	void distributorWithShop_requiresShopId_returnsShop() {
		assertThat(EmployeePurchaseDistributorScope.requireShopIdForDistributor(jwt("distributor", 129)))
				.isEqualTo(129);
	}

	@Test
	void adminWithoutShop_requiresShopId_allowsZero() {
		assertThat(EmployeePurchaseDistributorScope.requireShopIdForDistributor(jwt("admin", 0))).isEqualTo(0);
	}

	@Test
	void distributorListWithoutShop_requiresEmpty() {
		assertThat(EmployeePurchaseDistributorScope.distributorListRequiresEmpty(jwt("distributor", 0))).isTrue();
		assertThat(EmployeePurchaseDistributorScope.resolveListDistributorId(jwt("distributor", 0), null)).isNull();
	}

	@Test
	void distributorListWithShop_forcesOwnShop_ignoresQuery() {
		assertThat(EmployeePurchaseDistributorScope.resolveListDistributorId(jwt("distributor", 129), "99"))
				.isEqualTo(129);
	}

	@Test
	void adminList_optionalQueryFilter() {
		assertThat(EmployeePurchaseDistributorScope.resolveListDistributorId(jwt("admin", 0), "42")).isEqualTo(42);
		assertThat(EmployeePurchaseDistributorScope.resolveListDistributorId(jwt("admin", 0), null)).isNull();
	}

	@Test
	void assertRow_distributorForeignShop_rejected() {
		assertThatThrownBy(
						() ->
								EmployeePurchaseDistributorScope.assertRowOwnedByDistributorShop(
										99, jwt("distributor", 129)))
				.isInstanceOf(ResourceException.class)
				.hasMessage("未查询到数据");
	}

	@Test
	void assertRow_distributorOwnShop_ok() {
		EmployeePurchaseDistributorScope.assertRowOwnedByDistributorShop(129, jwt("distributor", 129));
	}

	@Test
	void assertRow_adminAnyShop_ok() {
		EmployeePurchaseDistributorScope.assertRowOwnedByDistributorShop(99, jwt("admin", 0));
	}

	private static Map<String, Object> jwt(String operatorType, int distributorId) {
		LinkedHashMap<String, Object> m = new LinkedHashMap<>();
		m.put("operator_type", operatorType);
		m.put("distributor_id", distributorId);
		m.put("company_id", 1L);
		return m;
	}
}
