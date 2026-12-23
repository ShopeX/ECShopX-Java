package cn.shopex.ecshopx.goods.service.resource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.service.items.ItemStoreService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemStoreService;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import cn.shopex.ecshopx.promotions.mapper.PromotionGroupsRelGoodsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.supplier.mapper.SupplierItemsMapper;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.SavepointManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

@SpringJUnitConfig(OrderStockCancelTransactionRedisTest.TxConfig.class)
class OrderStockCancelTransactionRedisTest {

	@Autowired private OrderStockResourcePort port;
	@Autowired private ItemsMapper itemsMapper;
	@Autowired private ItemStoreService itemStoreService;
	@Autowired private StringRedisTemplate companysRedisTemplate;
	@Autowired private PlatformTransactionManager transactionManager;

	private final AtomicInteger frozen = new AtomicInteger(2);

	@BeforeEach
	void stubPlatformPool() {
		reset(itemsMapper, itemStoreService, companysRedisTemplate);
		frozen.set(2);
		when(itemsMapper.selectOne(any())).thenAnswer(inv -> item(16L, 10, frozen.get()));
		when(itemsMapper.update(any(), any()))
				.thenAnswer(
						inv -> {
							frozen.addAndGet(-1);
							return 1;
						});
		@SuppressWarnings("unchecked")
		ValueOperations<String, String> valueOps = mock(ValueOperations.class);
		when(companysRedisTemplate.opsForValue()).thenReturn(valueOps);
		when(valueOps.get(any())).thenReturn(null);
	}

	@Test
	void laterCancelTransactionFailureDoesNotChangeRedisAvailable() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

		assertThrows(
				RuntimeException.class,
				() ->
						tx.executeWithoutResult(
								status -> {
									port.releaseStock(1L, 100L, List.of(platformLine()));
									throw new RuntimeException("invoice cancel failed");
								}));

		verify(itemStoreService, never()).adjustAvailableCache(eq(16L), anyInt(), anyLong());
	}

	@Test
	void nestedReleaseRollbackDoesNotChangeRedisAvailable() {
		TransactionTemplate outer = new TransactionTemplate(transactionManager);
		outer.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionTemplate nested = new TransactionTemplate(transactionManager);
		nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);

		outer.executeWithoutResult(
				status -> {
					assertThrows(
							RuntimeException.class,
							() ->
									nested.executeWithoutResult(
											nestedStatus -> {
												port.releaseStock(1L, 100L, List.of(platformLine()));
												throw new RuntimeException("coupon release failed");
											}));
					port.discardUncommittedReleaseCache();
				});

		verify(itemsMapper, atLeastOnce()).update(any(), any());
		verify(itemStoreService, never()).adjustAvailableCache(eq(16L), anyInt(), anyLong());
	}

	@Test
	void rolledBackNestedReleaseThenRetryIncrementsRedisOnce() {
		TransactionTemplate outer = new TransactionTemplate(transactionManager);
		outer.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionTemplate nested = new TransactionTemplate(transactionManager);
		nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);

		outer.executeWithoutResult(
				status -> {
					assertThrows(
							RuntimeException.class,
							() ->
									nested.executeWithoutResult(
											nestedStatus -> {
												port.releaseStock(1L, 100L, List.of(platformLine()));
												throw new RuntimeException("coupon release failed");
											}));
					port.discardUncommittedReleaseCache();
				});

		verify(itemsMapper, atLeastOnce()).update(any(), any());
		verify(itemStoreService, never()).adjustAvailableCache(eq(16L), anyInt(), anyLong());

		frozen.set(2);
		TransactionTemplate retry = new TransactionTemplate(transactionManager);
		retry.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		retry.executeWithoutResult(status -> port.releaseStock(1L, 100L, List.of(platformLine())));

		verify(itemStoreService, times(1)).adjustAvailableCache(16L, 1, 0L);
	}

	@Test
	void committedCancelTransactionIncrementsRedisAvailableAfterCommit() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

		tx.executeWithoutResult(status -> port.releaseStock(1L, 100L, List.of(platformLine())));

		verify(itemStoreService).adjustAvailableCache(16L, 1, 0L);
	}

	@Test
	void cacheSyncAfterCommittedReleaseDoesNotIncrementRedisAgain() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		tx.executeWithoutResult(status -> port.releaseStock(1L, 100L, List.of(platformLine())));
		verify(itemStoreService, times(1)).adjustAvailableCache(16L, 1, 0L);

		frozen.set(1);
		TransactionTemplate cacheSync = new TransactionTemplate(transactionManager);
		cacheSync.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		cacheSync.executeWithoutResult(
				status -> port.syncReleaseCacheIfBehind(1L, List.of(platformLine())));

		verify(itemStoreService, times(1)).adjustAvailableCache(16L, 1, 0L);
	}

	@Test
	void releaseAndCacheSyncInsideCancelTransactionIncrementsRedisOnce() {
		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		tx.executeWithoutResult(
				status -> {
					port.releaseStock(1L, 100L, List.of(platformLine()));
					port.syncReleaseCacheIfBehind(1L, List.of(platformLine()));
					verify(itemStoreService, never()).adjustAvailableCache(eq(16L), anyInt(), anyLong());
				});

		verify(itemStoreService, times(1)).adjustAvailableCache(16L, 1, 0L);
	}

	private static OrderResourceLine platformLine() {
		return new OrderResourceLine(1L, 16L, 1, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
	}

	private static Items item(long itemId, int store, int frozen) {
		Items row = new Items();
		row.setItemId(itemId);
		row.setCompanyId(1L);
		row.setStore(store);
		row.setStoreFrozen(frozen);
		return row;
	}

	@Configuration
	@EnableTransactionManagement
	static class TxConfig {

		@Bean
		PlatformTransactionManager transactionManager() {
			AbstractPlatformTransactionManager tm =
					new AbstractPlatformTransactionManager() {
				private final ThreadLocal<Object> current = new ThreadLocal<>();

				@Override
				protected Object doGetTransaction() {
					TxObject txObject = new TxObject();
					txObject.state = current.get();
					return txObject;
				}

				@Override
				protected boolean isExistingTransaction(Object transaction) {
					return ((TxObject) transaction).state != null;
				}

				@Override
				protected void doBegin(Object transaction, TransactionDefinition definition) {
					Object state = new Object();
					((TxObject) transaction).state = state;
					current.set(state);
				}

				@Override
				protected void doCommit(DefaultTransactionStatus status) {
					current.remove();
				}

				@Override
				protected void doRollback(DefaultTransactionStatus status) {
					current.remove();
				}
					};
			tm.setNestedTransactionAllowed(true);
			return tm;
		}

		private static final class TxObject implements SavepointManager {
			Object state;
			private int savepointSeq;

			@Override
			public Object createSavepoint() {
				return ++savepointSeq;
			}

			@Override
			public void rollbackToSavepoint(Object savepoint) {}

			@Override
			public void releaseSavepoint(Object savepoint) {}
		}

		@Bean
		ItemsMapper itemsMapper() {
			return mock(ItemsMapper.class);
		}

		@Bean
		DistributorItemsMapper distributorItemsMapper() {
			return mock(DistributorItemsMapper.class);
		}

		@Bean
		SupplierItemsMapper supplierItemsMapper() {
			return mock(SupplierItemsMapper.class);
		}

		@Bean
		PointsmallItemsMapper pointsmallItemsMapper() {
			return mock(PointsmallItemsMapper.class);
		}

		@Bean
		SeckillRelGoodsMapper seckillRelGoodsMapper() {
			return mock(SeckillRelGoodsMapper.class);
		}

		@Bean
		PromotionGroupsRelGoodsMapper promotionGroupsRelGoodsMapper() {
			return mock(PromotionGroupsRelGoodsMapper.class);
		}

		@Bean
		JdbcTemplate jdbcTemplate() {
			return mock(JdbcTemplate.class);
		}

		@Bean
		ItemStoreService itemStoreService() {
			return mock(ItemStoreService.class);
		}

		@Bean
		SupplierItemStoreService supplierItemStoreService() {
			return mock(SupplierItemStoreService.class);
		}

		@Bean
		OnlineRuleInventoryService onlineRuleInventoryService() {
			return mock(OnlineRuleInventoryService.class);
		}

		@Bean
		StringRedisTemplate companysRedisTemplate() {
			return mock(StringRedisTemplate.class);
		}

		@Bean
		OrderStockResourcePort orderStockResourcePort(
				ItemsMapper itemsMapper,
				DistributorItemsMapper distributorItemsMapper,
				SupplierItemsMapper supplierItemsMapper,
				PointsmallItemsMapper pointsmallItemsMapper,
				SeckillRelGoodsMapper seckillRelGoodsMapper,
				PromotionGroupsRelGoodsMapper promotionGroupsRelGoodsMapper,
				JdbcTemplate jdbcTemplate,
				ItemStoreService itemStoreService,
				SupplierItemStoreService supplierItemStoreService,
				OnlineRuleInventoryService onlineRuleInventoryService,
				StringRedisTemplate companysRedisTemplate,
				cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout) {
			return new OrderStockResourcePortImpl(
					itemsMapper,
					distributorItemsMapper,
					supplierItemsMapper,
					pointsmallItemsMapper,
					seckillRelGoodsMapper,
					promotionGroupsRelGoodsMapper,
					jdbcTemplate,
					itemStoreService,
					supplierItemStoreService,
					onlineRuleInventoryService,
					companysRedisTemplate,
					goodsSearchIndexDirtyFanout);
		}

		@Bean
		cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout() {
			return mock(cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout.class);
		}
	}
}
