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

package cn.shopex.ecshopx.point.service.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.point.domain.PointMember;
import cn.shopex.ecshopx.point.mapper.PointMemberMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPointResourcePortImplTest {

	@Mock
	private PointMemberMapper pointMemberMapper;

	@InjectMocks
	private OrderPointResourcePortImpl port;

	@Test
	void freezeIncreasesFrozenPointOnly() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(100L, 0L));
		when(pointMemberMapper.update(any(), any())).thenReturn(1);
		port.freezePoint(1L, 9L, 100L, 20);
		assertEquals(100L, port.lastPoint());
		assertEquals(20L, port.lastFrozenPoint());
	}

	@Test
	void confirmDeductsPointAndFrozen() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(100L, 20L));
		when(pointMemberMapper.update(any(), any())).thenReturn(1);
		port.confirmPoint(1L, 9L, 100L, 20);
		assertEquals(80L, port.lastPoint());
		assertEquals(0L, port.lastFrozenPoint());
	}

	@Test
	void freezeFailsWhenAvailableInsufficient() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(10L, 0L));
		assertThrows(ResourceException.class, () -> port.freezePoint(1L, 9L, 100L, 20));
	}

	private static PointMember member(long point, long frozen) {
		PointMember row = new PointMember();
		row.setUserId(9L);
		row.setCompanyId(1L);
		row.setPoint(point);
		row.setFrozenPoint(frozen);
		return row;
	}
}