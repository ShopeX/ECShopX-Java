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

package cn.shopex.ecshopx.goods.service.members;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.PresaleSubscribeWxaDetailLink;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsListMultiLangApplier;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PresaleSubscribeGoodsPortImplWxaDetailTest {

	@Mock
	ItemsRepository itemsRepository;

	@Mock
	ItemsListMultiLangApplier itemsListMultiLangApplier;

	@InjectMocks
	PresaleSubscribeGoodsPortImpl port;

	@Test
	void resolveWxaDetailLink_usesDefaultSkuAndDistributor() {
		Items def = new Items();
		def.setItemId(10685L);
		def.setDefaultItemId(10685L);
		def.setIsDefault(true);
		def.setDistributorId(88);
		Items other = new Items();
		other.setItemId(10686L);
		when(itemsRepository.listByCompanyIdAndGoodsId(38L, 500L, false)).thenReturn(List.of(other, def));

		PresaleSubscribeWxaDetailLink link = port.resolveWxaDetailLink(38L, 500L);

		assertThat(link).isNotNull();
		assertThat(link.itemId()).isEqualTo(10685L);
		assertThat(link.distributorId()).isEqualTo(88L);
	}

	@Test
	void resolveWxaDetailLink_usesDefaultItemIdNotSkuItemId() {
		Items def = new Items();
		def.setItemId(20002L);
		def.setDefaultItemId(20001L);
		def.setIsDefault(true);
		def.setDistributorId(0);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 99L, false)).thenReturn(List.of(def));

		PresaleSubscribeWxaDetailLink link = port.resolveWxaDetailLink(1L, 99L);

		assertThat(link).isNotNull();
		assertThat(link.itemId()).isEqualTo(20001L);
		assertThat(link.distributorId()).isEqualTo(0L);
	}
}