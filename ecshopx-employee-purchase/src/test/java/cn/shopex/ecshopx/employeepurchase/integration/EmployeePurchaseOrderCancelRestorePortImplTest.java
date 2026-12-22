package cn.shopex.ecshopx.employeepurchase.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.OrderNormalOrderHeaderReadPort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderItemsReadPort;
import cn.shopex.ecshopx.employeepurchase.domain.OrdersRelActivity;
import cn.shopex.ecshopx.employeepurchase.mapper.OrdersRelActivityMapper;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseOrderRestoreItemStoreService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchasePrepaidRestoreService;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.EmployeePurchasePassphraseOrderService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@ExtendWith(MockitoExtension.class)
class EmployeePurchaseOrderCancelRestorePortImplTest {

	@Mock private OrderNormalOrderHeaderReadPort orderNormalOrderHeaderReadPort;
	@Mock private OrderNormalOrderItemsReadPort orderNormalOrderItemsReadPort;
	@Mock private OrdersRelActivityMapper ordersRelActivityMapper;
	@Mock private EmployeePurchaseOrderRestoreItemStoreService employeePurchaseOrderRestoreItemStoreService;
	@Mock private EmployeePurchasePrepaidRestoreService employeePurchasePrepaidRestoreService;
	@Mock private EmployeePurchasePassphraseOrderService employeePurchasePassphraseOrderService;
	@Mock private StringRedisTemplate companysRedisTemplate;
	@Mock private ValueOperations<String, String> valueOperations;

	@InjectMocks private EmployeePurchaseOrderCancelRestorePortImpl port;

	private final AtomicBoolean restoreClaimed = new AtomicBoolean(false);

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrdersRelActivity.class);
	}

	@BeforeEach
	@AfterEach
	void clearTransactionSynchronization() {
		restoreClaimed.set(false);
		port.setTransactionManager(rollbackAwareTransactionManager());
		port.setCompanysRedisTemplate(companysRedisTemplate);
		org.mockito.Mockito.lenient().when(companysRedisTemplate.opsForValue()).thenReturn(valueOperations);
		org.mockito.Mockito.lenient()
				.when(valueOperations.setIfAbsent(anyString(), eq("1")))
				.thenAnswer(inv -> restoreClaimed.compareAndSet(false, true));
		org.mockito.Mockito.lenient()
				.when(companysRedisTemplate.hasKey(anyString()))
				.thenAnswer(inv -> restoreClaimed.get());
		org.mockito.Mockito.lenient()
				.when(companysRedisTemplate.delete(anyString()))
				.thenAnswer(
						inv -> {
							restoreClaimed.set(false);
							return true;
						});
		completeAndClearSynchronization(
				org.springframework.transaction.support.TransactionSynchronization.STATUS_COMMITTED);
		if (TransactionSynchronizationManager.hasResource(
				cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort
						.CANCEL_RESTORE_AFTER_COMMIT)) {
			TransactionSynchronizationManager.unbindResourceIfPossible(
					cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort
							.CANCEL_RESTORE_AFTER_COMMIT);
		}
	}

	@Test
	void overlappingRestoreAttemptsRestoreAggregatesOnlyOnce() throws Exception {
		OrdersRelActivity rel = baseRel();
		when(ordersRelActivityMapper.selectById(100L)).thenAnswer(inv -> snapshot(rel));
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		CountDownLatch firstEnteredRestore = new CountDownLatch(1);
		CountDownLatch releaseFirstRestore = new CountDownLatch(1);
		AtomicInteger restoreCalls = new AtomicInteger();
		org.mockito.Mockito.doAnswer(
						inv -> {
							int call = restoreCalls.incrementAndGet();
							if (call == 1) {
								firstEnteredRestore.countDown();
								if (!releaseFirstRestore.await(5, TimeUnit.SECONDS)) {
									throw new IllegalStateException("first restore was not released");
								}
							}
							return null;
						})
				.when(employeePurchaseOrderRestoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), any(OrdersRelActivity.class), anyInt(), any());

		ExecutorService pool = Executors.newFixedThreadPool(2);
		try {
			Future<?> first = pool.submit(() -> port.restoreOnOrderCancel(100L, 1L));
			org.junit.jupiter.api.Assertions.assertTrue(
					firstEnteredRestore.await(5, TimeUnit.SECONDS), "first restore should start");
			Future<?> second = pool.submit(() -> port.restoreOnOrderCancel(100L, 1L));
			second.get(5, TimeUnit.SECONDS);
			releaseFirstRestore.countDown();
			first.get(5, TimeUnit.SECONDS);
		} finally {
			releaseFirstRestore.countDown();
			pool.shutdownNow();
		}

		org.junit.jupiter.api.Assertions.assertEquals(1, restoreCalls.get());
		verify(employeePurchaseOrderRestoreItemStoreService, times(1))
				.restoreItemStoreAndAggregate(eq(1L), any(OrdersRelActivity.class), anyInt(), any());
	}

	@Test
	void restoreOnOrderCancelIsIdempotentAcrossRequests() {
		OrdersRelActivity rel = baseRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		port.restoreOnOrderCancel(100L, 1L);
		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchaseOrderRestoreItemStoreService, times(1))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	@Test
	void restoreOnOrderCancelRetriesWhenPreviousAttemptDidNotFinish() {
		OrdersRelActivity rel = baseRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));
		org.mockito.Mockito.doThrow(new RuntimeException("restore failed"))
				.doNothing()
				.when(employeePurchaseOrderRestoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

		try {
			port.restoreOnOrderCancel(100L, 1L);
		} catch (RuntimeException ignored) {
			// first restore failed, leftover retries from order cancel qty
		}
		org.junit.jupiter.api.Assertions.assertFalse(restoreClaimed.get());
		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	@Test
	void restoreOnOrderCancelDoesNotUseRequiresNewOnPublicEntry() throws Exception {
		Method method =
				EmployeePurchaseOrderCancelRestorePortImpl.class.getMethod(
						"restoreOnOrderCancel", long.class, long.class);
		Transactional transactional = method.getAnnotation(Transactional.class);
		org.junit.jupiter.api.Assertions.assertNull(transactional);
	}

	@Test
	void failedSecondRestoreStepLeavesRestoreUnclaimedAndSuccessRetryDoesNotRestoreTwice() {
		OrdersRelActivity rel = baseRel();
		rel.setPurchaseMode("prepaid_point");
		rel.setPrepaidPayableFee(100);
		rel.setRestoredPrepaidFee(0);
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));
		org.mockito.Mockito.doThrow(new RuntimeException("aggregate restore failed"))
				.doNothing()
				.when(employeePurchaseOrderRestoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

		try {
			port.restoreOnOrderCancel(100L, 1L);
		} catch (RuntimeException ignored) {
			// second restore step failed
		}

		org.junit.jupiter.api.Assertions.assertFalse(restoreClaimed.get());
		verify(employeePurchasePrepaidRestoreService, times(1)).restoreRemainingOrPartial(rel, 0);

		port.restoreOnOrderCancel(100L, 1L);

		org.junit.jupiter.api.Assertions.assertTrue(restoreClaimed.get());
		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchasePrepaidRestoreService, times(2)).restoreRemainingOrPartial(rel, 0);
		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	@Test
	void redisPendingAfterDbRestoreRetriesQuotaReleaseWithoutRepeatingDbRestore() {
		OrdersRelActivity rel = baseRel();
		rel.setPurchaseMode("prepaid_point");
		rel.setParticipateQuotaOrderConsumed(true);
		restoreClaimed.set(true);
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);

		org.junit.jupiter.api.Assertions.assertFalse(port.isCancelRestoreDone(1L, 100L));

		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchasePrepaidRestoreService, never()).restoreRemainingOrPartial(rel, 0);
		verify(employeePurchaseOrderRestoreItemStoreService, never())
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		verify(employeePurchasePassphraseOrderService).releaseQuotaOnCancel(rel);
	}

	@Test
	void restoreWaitsUntilCancelCommitsAndSkipsIfCancelRollsBack() {
		OrdersRelActivity rel = baseRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			port.restoreOnOrderCancel(100L, 1L);
			verify(employeePurchaseOrderRestoreItemStoreService, never())
					.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

			for (org.springframework.transaction.support.TransactionSynchronization synchronization :
					org.springframework.transaction.support.TransactionSynchronizationManager
							.getSynchronizations()) {
				synchronization.afterCompletion(
						org.springframework.transaction.support.TransactionSynchronization.STATUS_ROLLED_BACK);
			}
			verify(employeePurchaseOrderRestoreItemStoreService, never())
					.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		} finally {
			completeAndClearSynchronization(
					org.springframework.transaction.support.TransactionSynchronization.STATUS_ROLLED_BACK);
		}

		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			port.restoreOnOrderCancel(100L, 1L);
			verify(employeePurchaseOrderRestoreItemStoreService, never())
					.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			for (org.springframework.transaction.support.TransactionSynchronization synchronization :
					org.springframework.transaction.support.TransactionSynchronizationManager
							.getSynchronizations()) {
				synchronization.afterCommit();
			}
			verify(employeePurchaseOrderRestoreItemStoreService, times(1))
					.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		} finally {
			completeAndClearSynchronization(
					org.springframework.transaction.support.TransactionSynchronization.STATUS_COMMITTED);
		}
	}

	@Test
	void restoreOnOrderCancelRunsImmediatelyWhenAlreadyInAfterCommit() {
		OrdersRelActivity rel = baseRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
					new org.springframework.transaction.support.TransactionSynchronization() {
						@Override
						public void afterCommit() {
							port.restoreOnOrderCancel(100L, 1L);
						}
					});
			org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
					false);
			java.util.List<org.springframework.transaction.support.TransactionSynchronization> snapshot =
					new java.util.ArrayList<>(
							org.springframework.transaction.support.TransactionSynchronizationManager
									.getSynchronizations());
			for (org.springframework.transaction.support.TransactionSynchronization synchronization : snapshot) {
				synchronization.afterCommit();
			}
			verify(employeePurchaseOrderRestoreItemStoreService, times(1))
					.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		} finally {
			completeAndClearSynchronization(
					org.springframework.transaction.support.TransactionSynchronization.STATUS_COMMITTED);
		}
	}

	private static OrdersRelActivity baseRel() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		return rel;
	}

	private PlatformTransactionManager rollbackAwareTransactionManager() {
		return new AbstractPlatformTransactionManager() {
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
	}

	private static final class TxObject {
		Object state;
	}

	private static OrdersRelActivity snapshot(OrdersRelActivity source) {
		OrdersRelActivity copy = new OrdersRelActivity();
		copy.setOrderId(source.getOrderId());
		copy.setCompanyId(source.getCompanyId());
		copy.setEnterpriseId(source.getEnterpriseId());
		copy.setActivityId(source.getActivityId());
		copy.setUserId(source.getUserId());
		copy.setPurchaseMode(source.getPurchaseMode());
		copy.setParticipateQuotaOrderConsumed(source.getParticipateQuotaOrderConsumed());
		return copy;
	}

	private static void completeAndClearSynchronization(int status) {
		if (org.springframework.transaction.support.TransactionSynchronizationManager
				.isSynchronizationActive()) {
			for (org.springframework.transaction.support.TransactionSynchronization synchronization :
					org.springframework.transaction.support.TransactionSynchronizationManager
							.getSynchronizations()) {
				synchronization.afterCompletion(status);
			}
			org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
		}
		org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(
				false);
	}
}
