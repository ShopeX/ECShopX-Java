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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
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
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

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

	@Mock
	private cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper normalOrdersItemsMapper;

	@Mock
	private cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper orderPromotionsMapper;

	@Mock
	private cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort presaleLimitReservationPort;

	private OrderQuotaResourcePortImpl port;

	@BeforeEach
	void setUp() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, LimitPersonPromotions.class);
		TableInfoHelper.initTableInfo(
				assistant, cn.shopex.ecshopx.orders.domain.NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(assistant, cn.shopex.ecshopx.orders.domain.OrderPromotions.class);
		LimitPersonBuyService limitPersonBuyService =
				new LimitPersonBuyService(limitPersonPromotionsMapper, limitPromotionsMapper);
		SeckillUserBuysStoreService seckillUserBuysStoreService =
				new SeckillUserBuysStoreService(companysRedisTemplate);
		port =
				new OrderQuotaResourcePortImpl(
						limitPersonBuyService,
						seckillUserBuysStoreService,
						normalOrdersItemsMapper,
						orderPromotionsMapper,
						presaleLimitReservationPort);
	}

	@Test
	void reserveCreatesReservedLimitRow() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		when(limitPersonPromotionsMapper.selectOne(any())).thenReturn(null);
		LimitPromotions limit = new LimitPromotions();
		limit.setLimitId(10L);
		limit.setStartTime(now - 100);
		limit.setEndTime(now + 1000);
		limit.setRule("{\"day\":0,\"limit\":5}");
		when(limitPromotionsMapper.selectById(10L)).thenReturn(limit);
		when(limitPersonPromotionsMapper.insert(any(LimitPersonPromotions.class))).thenReturn(1);

		port.reserveQuota(1L, 9L, 100L, List.of(limitLine()));

		ArgumentCaptor<LimitPersonPromotions> captor = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).insert(captor.capture());
		LimitPersonPromotions inserted = captor.getValue();
		assertThat(inserted.getReserveStatus()).isEqualTo("RESERVED");
		assertThat(inserted.getOrderId()).isEqualTo(100L);
		assertThat(inserted.getNumber()).isEqualTo(2L);
		assertThat(inserted.getLimitId()).isEqualTo(10L);
	}

	@Test
	void platformStockLineDoesNotInsertLimitRow() {
		OrderResourceLine platformStock =
				new OrderResourceLine(1L, 16L, 2, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
		port.reserveQuota(1L, 9L, 100L, List.of(platformStock));
		verify(limitPersonPromotionsMapper, never()).insert(any(LimitPersonPromotions.class));
	}

	@Test
	void distributorStockLineDoesNotInsertLimitRow() {
		OrderResourceLine distributorStock =
				new OrderResourceLine(1L, 16L, 2, "DISTRIBUTOR", 5L, 0L, 0, "logistics", "normal", false, false);
		port.reserveQuota(1L, 9L, 100L, List.of(distributorStock));
		verify(limitPersonPromotionsMapper, never()).insert(any(LimitPersonPromotions.class));
	}

	@Test
	void seckillOrderPlatformStockLineDoesNotReserveSeckillQuota() {
		OrderResourceLine seckillStockLine =
				new OrderResourceLine(1L, 16L, 2, "PLATFORM", 0L, 88L, 0, "logistics", "seckill", false, false);
		port.reserveQuota(1L, 9L, 100L, List.of(seckillStockLine));
		verify(companysRedisTemplate, never()).opsForHash();
	}

	@Test
	void missingLimitActivityThrows() {
		when(limitPersonPromotionsMapper.selectOne(any())).thenReturn(null);
		when(limitPromotionsMapper.selectById(10L)).thenReturn(null);

		assertThatThrownBy(() -> port.reserveQuota(1L, 9L, 100L, List.of(limitLine())))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("限购活动不存在");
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
		when(limitPersonPromotionsMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		port.releaseQuota(1L, 9L, 100L, List.of(limitLine()));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<LimitPersonPromotions>> updateRow =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(limitPersonPromotionsMapper).update(eq(null), updateRow.capture());
		assertThat(updateRow.getValue().getSqlSet()).contains("reserve_status");
		assertThat(updateRow.getValue().getParamNameValuePairs().values()).contains(0L, "RELEASED");
	}

	@Test
	void seckillReserveIncrementsRedisQtyAndPrice() {
		when(companysRedisTemplate.opsForHash()).thenReturn(hashOperations);

		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 3, "SECKILL_QUOTA", 0L, 501L, 1500, "logistics", "seckill", false, false);
		port.reserveQuota(1L, 9L, 100L, List.of(seckillQuota));

		verify(hashOperations).increment("seckill_buy_data:1", "user_buy_store:501:9:16", 3);
		verify(hashOperations).increment("seckill_buy_data:1", "user_buy_price:501:9:16", 1500L);
		verify(hashOperations).increment("seckill_buy_data:1", "user_buy_total_store:501:9", 3);
		verify(hashOperations).increment("seckill_buy_data:1", "user_buy_total_price:501:9", 1500L);
	}

	@Test
	void seckillReleaseDecrementsRedisQtyAndPrice() {
		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(1L);

		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);
		port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));

		verify(companysRedisTemplate)
				.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
	}

	@Test
	void seckillRedisReleaseWaitsUntilCancelCommitsAndSkipsIfCancelRollsBack() {
		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);

		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));
			verify(companysRedisTemplate, never())
					.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());

			for (org.springframework.transaction.support.TransactionSynchronization synchronization :
					org.springframework.transaction.support.TransactionSynchronizationManager
							.getSynchronizations()) {
				synchronization.afterCompletion(
						org.springframework.transaction.support.TransactionSynchronization.STATUS_ROLLED_BACK);
			}
			verify(companysRedisTemplate, never())
					.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
		} finally {
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
		}

		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(1L);
		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));
			verify(companysRedisTemplate, never())
					.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			for (org.springframework.transaction.support.TransactionSynchronization synchronization :
					org.springframework.transaction.support.TransactionSynchronizationManager
							.getSynchronizations()) {
				synchronization.afterCommit();
			}
			verify(companysRedisTemplate)
					.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
		} finally {
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void limitReleaseStillRunsInsideCancelTransaction() {
		LimitPersonPromotions existing = new LimitPersonPromotions();
		existing.setId(7L);
		existing.setNumber(2L);
		existing.setReserveStatus("RESERVED");
		when(limitPersonPromotionsMapper.selectOne(any())).thenReturn(existing);
		when(limitPersonPromotionsMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			port.releaseQuota(1L, 9L, 100L, List.of(limitLine()));
			verify(limitPersonPromotionsMapper).update(eq(null), any(LambdaUpdateWrapper.class));
		} finally {
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void seckillReleaseIsIdempotentForSameOrder() {
		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(1L, 0L);

		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);
		port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));
		port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));

		verify(companysRedisTemplate, org.mockito.Mockito.times(2))
				.execute(any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any());
	}

	@Test
	void secondSeckillPartialCancelReleasesNewQtyAndLeftoverDoesNotDecrementAgain() {
		java.util.concurrent.atomic.AtomicInteger already = new java.util.concurrent.atomic.AtomicInteger();
		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenAnswer(
						invocation -> {
							Object cancelStore = invocation.getArgument(3);
							int target = Integer.parseInt(String.valueOf(cancelStore));
							if (target <= already.get()) {
								return 0L;
							}
							already.set(target);
							return 1L;
						});

		OrderResourceLine first =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);
		OrderResourceLine second =
				new OrderResourceLine(2L, 16L, 2, "SECKILL_QUOTA", 0L, 501L, 1000, "logistics", "seckill", false, false);
		port.releaseQuota(1L, 9L, 100L, List.of(first));
		port.releaseQuota(1L, 9L, 100L, List.of(second));
		assertThat(already.get()).isEqualTo(2);
		port.releaseQuota(1L, 9L, 100L, List.of(second));
		assertThat(already.get()).isEqualTo(2);
	}

	@Test
	void concurrentSeckillLeftoverRetryReleasesQuotaOnce() {
		when(companysRedisTemplate.execute(
						any(RedisScript.class), anyList(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(1L, 0L);

		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 501L, 500, "logistics", "seckill", false, false);
		port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));
		port.releaseQuota(1L, 9L, 100L, List.of(seckillQuota));

		verify(hashOperations, never()).increment("seckill_buy_data:1", "user_buy_store:501:9:16", -1L);
	}

	@Test
	void releaseQuotaAlsoReleasesPresaleLimitReservation() {
		port.releaseQuota(1L, 9L, 100L, List.of());

		verify(presaleLimitReservationPort).release(1L, 100L);
	}

	@Test
	void partialCancelReleasesPresaleLimitByCanceledQtyOnly() {
		cn.shopex.ecshopx.orders.domain.NormalOrdersItems item =
				new cn.shopex.ecshopx.orders.domain.NormalOrdersItems();
		item.setCompanyId(1L);
		item.setOrderId(100L);
		item.setItemId(16L);
		item.setNum(3);
		item.setCancelItemNum(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));

		port.releaseQuota(
				1L,
				9L,
				100L,
				List.of(new OrderResourceLine(1L, 16L, 1, "PLATFORM", 0L, 0L, 0, "logistics", "normal", true, false)));

		verify(presaleLimitReservationPort).releaseToRemainingQty(1L, 100L, 2);
		verify(presaleLimitReservationPort, never()).release(1L, 100L);
	}

	@Test
	void wholeRemainingCancelReleasesRestPresaleLimit() {
		cn.shopex.ecshopx.orders.domain.NormalOrdersItems item =
				new cn.shopex.ecshopx.orders.domain.NormalOrdersItems();
		item.setCompanyId(1L);
		item.setOrderId(100L);
		item.setItemId(16L);
		item.setNum(3);
		item.setDeliveryItemNum(1);
		item.setCancelItemNum(2);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));

		port.releaseQuota(1L, 9L, 100L, List.of());

		verify(presaleLimitReservationPort).releaseToRemainingQty(1L, 100L, 1);
		verify(presaleLimitReservationPort, never()).release(1L, 100L);
	}

	@Test
	void hasUnreleasedSeckillQuotaUsesPromotionActivityIdWhenItemActIdMissing() {
		cn.shopex.ecshopx.orders.domain.NormalOrdersItems item =
				new cn.shopex.ecshopx.orders.domain.NormalOrdersItems();
		item.setCompanyId(1L);
		item.setOrderId(100L);
		item.setItemId(16L);
		item.setActId(0L);
		item.setCancelItemNum(2);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		cn.shopex.ecshopx.orders.domain.OrderPromotions promo =
				new cn.shopex.ecshopx.orders.domain.OrderPromotions();
		promo.setMoid(100L);
		promo.setItemId(16L);
		promo.setActivityId(501L);
		promo.setActivityType("limited_time_sale");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(promo));
		when(companysRedisTemplate.opsForHash()).thenReturn(hashOperations);
		when(hashOperations.get("seckill_buy_data:1", "order_quota_released:100:501:16")).thenReturn("0");

		assertThat(port.hasUnreleasedSeckillQuota(1L, 100L)).isTrue();
	}

	private static OrderResourceLine limitLine() {
		return new OrderResourceLine(1L, 16L, 2, "LIMIT", 0L, 10L, 0, "logistics", "normal", false, false);
	}
}