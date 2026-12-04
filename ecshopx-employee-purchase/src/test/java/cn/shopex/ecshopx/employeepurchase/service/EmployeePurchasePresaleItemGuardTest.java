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
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.goods.domain.Items;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeePurchasePresaleItemGuardTest {

	@Mock
	GoodsPresaleStatusPort goodsPresaleStatusPort;

	EmployeePurchasePresaleItemGuard guard;

	@BeforeEach
	void setUp() {
		guard = new EmployeePurchasePresaleItemGuard(goodsPresaleStatusPort);
	}

	@Test
	void assertNotActivePresale_rejectsPresaleSku() {
		when(goodsPresaleStatusPort.activePresaleItemIds(11L, List.of(100L))).thenReturn(Set.of(100L));

		assertThatThrownBy(() -> guard.assertNotActivePresale(11L, 100L))
				.isInstanceOf(BadRequestException.class)
				.hasMessage(EmployeePurchasePresaleItemGuard.MESSAGE);
	}

	@Test
	void withoutActivePresale_stripsPresaleRows() {
		Items normal = new Items();
		normal.setItemId(10L);
		Items presale = new Items();
		presale.setItemId(20L);
		when(goodsPresaleStatusPort.activePresaleItemIds(11L, List.of(10L, 20L))).thenReturn(Set.of(20L));

		assertThat(guard.withoutActivePresale(11L, List.of(normal, presale)))
				.extracting(Items::getItemId)
				.containsExactly(10L);
	}
}