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

package cn.shopex.ecshopx.promotions.service.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.promotions.domain.LimitPersonPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.mapper.LimitPersonPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class OrderQuotaResourcePortImplTest {

	@Mock
	private LimitPersonPromotionsMapper limitPersonPromotionsMapper;

	@Mock
	private LimitPromotionsMapper limitPromotionsMapper;

	@Mock
	private StringRedisTemplate companysRedisTemplate;

	@Mock
	private HashOperations<String, Object, Object> hashOperations;

	private OrderQuotaResourcePortImpl port;

	@BeforeEach
	void setUp() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, LimitPersonPromotions.class);
		LimitPersonBuyService limitPersonBuyService =
				new LimitPersonBuyService(limitPersonPromotionsMapper, limitPromotionsMapper);
		SeckillUserBuysStoreService seckillUserBuysStoreService =
				new SeckillUserBuysStoreService(companysRedisTemplate);
		port = new OrderQuotaResourcePortImpl(limitPersonBuyService, seckillUserBuysStoreService);
	}

	@Test
	void reserveCreatesReservedLimitRow() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		when(limitPersonPromotionsMapper.selectOne(any())).thenReturn(null);
		LimitPromotions limit = new LimitPromotions();
		limit.setLimitId(1L);
		limit.setStartTime(now - 100);
		limit.setEndTime(now + 1000);
		when(limitPromotionsMapper.selectById(1L)).thenReturn(limit);
		when(limitPersonPromotionsMapper.insert(any(LimitPersonPromotions.class))).thenReturn(1);

		port.reserveQuota(1L, 9L, 100L, List.of(limitLine()));

		ArgumentCaptor<LimitPersonPromotions> captor = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).insert(captor.capture());
		LimitPersonPromotions inserted = captor.getValue();
		assertThat(inserted.getReserveStatus()).isEqualTo("RESERVED");
		assertThat(inserted.getOrderId()).isEqualTo(100L);
		assertThat(inserted.getNumber()).isEqualTo(2L);
		assertThat(inserted.getLimitId()).isEqualTo(1L);
	}

	@Test
	void confirmMarksQuotaConfirmed() {
		when(limitPersonPromotionsMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		port.confirmQuota(1L, 100L);

		verify(limitPersonPromotionsMapper).update(any(), any(LambdaUpdateWrapper.class));
	}

	@Test
	void unpaidCancelReleasesReservedQuota() {
		LimitPersonPromotions existing = new LimitPersonPromotions();
		existing.setId(7L);
		existing.setNumber(2L);
		existing.setReserveStatus("RESERVED");
		when(limitPersonPromotionsMapper.selectOne(any())).thenReturn(existing);

		port.releaseQuota(1L, 9L, 100L, List.of(limitLine()));

		ArgumentCaptor<LimitPersonPromotions> updateRow = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).updateById(updateRow.capture());
		assertThat(updateRow.getValue().getReserveStatus()).isEqualTo("RELEASED");
		assertThat(updateRow.getValue().getNumber()).isZero();
	}

	@Test
	void reserveSkipsUnknownPoolType() {
		OrderResourceLine stockOnly =
				new OrderResourceLine(1L, 16L, 2, "DISTRIBUTOR", 5L, 0L, 0, "logistics", "normal", false, false);
		port.reserveQuota(1L, 9L, 100L, List.of(stockOnly));
		verify(limitPersonPromotionsMapper, never()).insert(any(LimitPersonPromotions.class));
	}

	private static OrderResourceLine limitLine() {
		return new OrderResourceLine(1L, 16L, 2, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
	}
}