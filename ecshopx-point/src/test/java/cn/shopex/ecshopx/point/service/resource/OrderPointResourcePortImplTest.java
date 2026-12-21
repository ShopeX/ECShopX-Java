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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.point.domain.PointMember;
import cn.shopex.ecshopx.point.mapper.PointMemberMapper;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPointResourcePortImplTest {

	@Mock
	private PointMemberMapper pointMemberMapper;

	@Mock
	private PointMemberCancelOrderReturnPointsService pointMemberCancelOrderReturnPointsService;

	@InjectMocks
	private OrderPointResourcePortImpl port;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), PointMember.class);
	}

	@Test
	void freezeIncreasesFrozenPointOnly() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(100L, 0L));
		when(pointMemberMapper.update(any(), any())).thenReturn(1);
		port.freezePoint(1L, 9L, 100L, 20);
		LambdaUpdateWrapper<PointMember> update = captureUpdate();
		assertThat(update.getSqlSet()).isEqualTo("frozen_point = frozen_point + 20");
		assertThat(update.getSqlSet()).doesNotContain("point = point -");
		assertThat(sqlSegment(update)).contains("point - frozen_point >=");
	}

	@Test
	void confirmDeductsPointAndFrozen() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(100L, 20L));
		when(pointMemberMapper.update(any(), any())).thenReturn(1);
		when(pointMemberMapper.insertOrderPointDeductionLog(
						anyLong(), anyLong(), anyInt(), anyString(), anyInt(), anyString(), anyInt()))
				.thenReturn(1);
		port.confirmPoint(1L, 9L, 100L, 20);
		LambdaUpdateWrapper<PointMember> update = captureUpdate();
		assertThat(update.getSqlSet()).isEqualTo("point = point - 20, frozen_point = frozen_point - 20");
		assertThat(sqlSegment(update)).contains("frozen_point >=").contains("point >=");
		verify(pointMemberMapper)
				.insertOrderPointDeductionLog(eq(9L), eq(1L), eq(12), anyString(), eq(20), eq("100"), anyInt());
	}

	@Test
	void freezeFailsWhenAvailableInsufficient() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(10L, 0L));
		assertThrows(ResourceException.class, () -> port.freezePoint(1L, 9L, 100L, 20));
		verify(pointMemberMapper, never()).update(any(), any());
	}

	@Test
	void releaseUnconfirmedDecreasesFrozenOnly() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(80L, 20L));
		when(pointMemberMapper.update(any(), any())).thenReturn(1);
		port.releasePoint(1L, 9L, 100L, 20, false);
		LambdaUpdateWrapper<PointMember> update = captureUpdate();
		assertThat(update.getSqlSet()).isEqualTo("frozen_point = frozen_point - 20");
		assertThat(update.getSqlSet()).doesNotContain("point = point -");
		verify(pointMemberCancelOrderReturnPointsService, never())
				.cancelOrderReturnBackPoints(anyLong(), anyLong(), anyInt(), anyLong());
	}

	@Test
	void unpaidLeftoverFalseWhenFrozenExplainedByOtherOpenOrders() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(80L, 20L));
		assertThat(port.hasUnreleasedPoint(1L, 9L, 100L, 20, false, 20)).isFalse();
	}

	@Test
	void unpaidLeftoverTrueWhenSurplusCoversThisOrder() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(80L, 40L));
		assertThat(port.hasUnreleasedPoint(1L, 9L, 100L, 20, false, 20)).isTrue();
	}

	@Test
	void unpaidLeftoverReadFailureIsNotTreatedAsReleased() {
		when(pointMemberMapper.selectOne(any())).thenThrow(new RuntimeException("member read failed"));
		assertThrows(RuntimeException.class, () -> port.hasUnreleasedPoint(1L, 9L, 100L, 20, false, 0));
	}

	@Test
	void releaseAlreadyConfirmedDelegatesToCancelReturn() {
		port.releasePoint(1L, 9L, 100L, 20, true);
		verify(pointMemberCancelOrderReturnPointsService).cancelOrderReturnBackPoints(9L, 1L, 20, 100L);
		verify(pointMemberMapper, never()).selectOne(any());
		verify(pointMemberMapper, never()).update(any(), any());
	}

	private LambdaUpdateWrapper<PointMember> captureUpdate() {
		ArgumentCaptor<LambdaUpdateWrapper<PointMember>> captor =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(pointMemberMapper).update(eq(null), captor.capture());
		return captor.getValue();
	}

	private static String sqlSegment(LambdaUpdateWrapper<PointMember> update) {
		String custom = update.getCustomSqlSegment();
		String segment = update.getSqlSegment();
		return ((custom == null ? "" : custom) + " " + (segment == null ? "" : segment)).trim();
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