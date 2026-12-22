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

package cn.shopex.ecshopx.kaquan.service.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderCancelUserDiscountRestorePort;
import cn.shopex.ecshopx.kaquan.domain.UserDiscount;
import cn.shopex.ecshopx.kaquan.mapper.UserDiscountMapper;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmSettingReadPort;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCouponResourcePortImplTest {

	@Mock
	private UserDiscountMapper userDiscountMapper;

	@Mock
	private OrderCancelUserDiscountRestorePort orderCancelUserDiscountRestorePort;

	@Mock
	private DmCrmSettingReadPort dmCrmSettingReadPort;

	@InjectMocks
	private OrderCouponResourcePortImpl port;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), UserDiscount.class);
	}

	@Test
	void freezeLocksUnusedCoupon() {
		when(userDiscountMapper.selectOne(any())).thenReturn(unused("CODE-1"));
		when(userDiscountMapper.update(any(), any())).thenReturn(1);
		port.freezeCoupon(1L, 9L, 100L, List.of("CODE-1"));
		assertEquals(100L, port.lastLockOrderId());
		assertEquals(1, port.lastStatus());
	}

	@Test
	void confirmConsumesLockedCoupon() {
		when(userDiscountMapper.selectOne(any())).thenReturn(locked("CODE-1", 100L));
		when(userDiscountMapper.update(any(), any())).thenReturn(1);
		port.confirmCoupon(1L, 9L, 100L);
		assertEquals(2, port.lastStatus());
	}

	@Test
	void secondOrderCannotFreezeSameCoupon() {
		when(userDiscountMapper.selectOne(any())).thenReturn(locked("CODE-1", 100L));
		assertThrows(ResourceException.class, () -> port.freezeCoupon(1L, 9L, 101L, List.of("CODE-1")));
	}

	@Test
	void confirmedCouponNotReturnedWhenPointIntegrationOpen() {
		when(dmCrmSettingReadPort.isPointIntegrationOpen(1L)).thenReturn(true);

		port.releaseCoupon(1L, 9L, 100L, true);

		verify(orderCancelUserDiscountRestorePort, never()).callbackUserCard(any(), anyLong());
	}

	@Test
	void confirmedCouponReturnedWhenPointIntegrationClosed() {
		when(dmCrmSettingReadPort.isPointIntegrationOpen(1L)).thenReturn(false);
		when(userDiscountMapper.selectList(any())).thenReturn(List.of(consumed("CODE-1", 100L)));

		port.releaseCoupon(1L, 9L, 100L, true);

		verify(orderCancelUserDiscountRestorePort).callbackUserCard("CODE-1", 100L);
	}

	@Test
	void unpaidCouponUnlockedWhenPointIntegrationOpen() {
		when(userDiscountMapper.selectList(any())).thenReturn(List.of(locked("CODE-1", 100L)));
		when(userDiscountMapper.update(any(), any())).thenReturn(1);

		port.releaseCoupon(1L, 9L, 100L, false);

		verify(userDiscountMapper).update(eq(null), any());
		verify(orderCancelUserDiscountRestorePort, never()).callbackUserCard(any(), anyLong());
	}

	@Test
	void confirmedCouponCodesNotReturnedWhenPointIntegrationOpen() {
		when(dmCrmSettingReadPort.isPointIntegrationOpen(1L)).thenReturn(true);

		port.releaseCouponCodes(1L, 9L, 100L, true, List.of("CODE-1"));

		verify(orderCancelUserDiscountRestorePort, never()).callbackUserCard(any(), anyLong());
	}

	private static UserDiscount unused(String code) {
		UserDiscount row = new UserDiscount();
		row.setCode(code);
		row.setStatus(1);
		row.setLockOrderId(0L);
		return row;
	}

	private static UserDiscount locked(String code, long orderId) {
		UserDiscount row = unused(code);
		row.setLockOrderId(orderId);
		return row;
	}

	private static UserDiscount consumed(String code, long orderId) {
		UserDiscount row = unused(code);
		row.setStatus(2);
		row.setTransId(String.valueOf(orderId));
		row.setLockOrderId(0L);
		return row;
	}
}