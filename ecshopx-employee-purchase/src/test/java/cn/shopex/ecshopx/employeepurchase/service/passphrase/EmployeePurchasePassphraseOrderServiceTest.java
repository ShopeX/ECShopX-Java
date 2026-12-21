package cn.shopex.ecshopx.employeepurchase.service.passphrase;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.employeepurchase.domain.OrdersRelActivity;
import cn.shopex.ecshopx.employeepurchase.mapper.ActivityEnterpriseParticipateUserMapper;
import cn.shopex.ecshopx.employeepurchase.mapper.OrdersRelActivityMapper;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityDataService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@ExtendWith(MockitoExtension.class)
class EmployeePurchasePassphraseOrderServiceTest {

	@Mock private EmployeePurchaseActivityDataService employeePurchaseActivityDataService;
	@Mock private ActivityPassphraseService activityPassphraseService;
	@Mock private EmployeePassphraseService employeePassphraseService;
	@Mock private PassphraseParticipateQuotaRedisService passphraseParticipateQuotaRedisService;
	@Mock private ActivityEnterpriseParticipateUserMapper activityEnterpriseParticipateUserMapper;
	@Mock private OrdersRelActivityMapper ordersRelActivityMapper;

	@InjectMocks private EmployeePurchasePassphraseOrderService service;

	@AfterEach
	void clearTx() {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void rolledBackRestoreDoesNotIncrementRedis() {
		OrdersRelActivity rel = consumedRel();
		TransactionSynchronizationManager.initSynchronization();

		service.releaseQuotaOnCancel(rel);

		verify(passphraseParticipateQuotaRedisService, never())
				.releaseOneSlotForOrder(anyLong(), anyLong(), anyLong(), anyLong());
		org.junit.jupiter.api.Assertions.assertTrue(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));

		for (TransactionSynchronization synchronization :
				TransactionSynchronizationManager.getSynchronizations()) {
			synchronization.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
		}

		verify(passphraseParticipateQuotaRedisService, never()).releaseOneSlotForOrder(1L, 3L, 2L, 100L);
		org.junit.jupiter.api.Assertions.assertTrue(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));
	}

	@Test
	void successfulRestoreRetryDoesNotIncrementRedisTwice() {
		OrdersRelActivity rel = consumedRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		TransactionSynchronizationManager.initSynchronization();

		service.releaseQuotaOnCancel(rel);
		verify(passphraseParticipateQuotaRedisService, never())
				.releaseOneSlotForOrder(anyLong(), anyLong(), anyLong(), anyLong());

		for (TransactionSynchronization synchronization :
				TransactionSynchronizationManager.getSynchronizations()) {
			synchronization.afterCommit();
		}

		verify(passphraseParticipateQuotaRedisService, times(1)).releaseOneSlotForOrder(1L, 3L, 2L, 100L);
		org.junit.jupiter.api.Assertions.assertFalse(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));

		TransactionSynchronizationManager.clearSynchronization();
		TransactionSynchronizationManager.initSynchronization();
		service.releaseQuotaOnCancel(rel);
		for (TransactionSynchronization synchronization :
				TransactionSynchronizationManager.getSynchronizations()) {
			synchronization.afterCommit();
		}

		verify(passphraseParticipateQuotaRedisService, times(1)).releaseOneSlotForOrder(1L, 3L, 2L, 100L);
	}

	@Test
	void redisFailureAfterCommitLeavesQuotaConsumedForRetry() {
		OrdersRelActivity rel = consumedRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		org.mockito.Mockito.doThrow(new RuntimeException("redis release failed"))
				.doNothing()
				.when(passphraseParticipateQuotaRedisService)
				.releaseOneSlotForOrder(1L, 3L, 2L, 100L);
		TransactionSynchronizationManager.initSynchronization();

		service.releaseQuotaOnCancel(rel);
		try {
			for (TransactionSynchronization synchronization :
					TransactionSynchronizationManager.getSynchronizations()) {
				synchronization.afterCommit();
			}
		} catch (RuntimeException ignored) {
			// Redis release failed after DB commit
		}

		org.junit.jupiter.api.Assertions.assertTrue(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));

		TransactionSynchronizationManager.clearSynchronization();
		TransactionSynchronizationManager.initSynchronization();
		service.releaseQuotaOnCancel(rel);
		for (TransactionSynchronization synchronization :
				TransactionSynchronizationManager.getSynchronizations()) {
			synchronization.afterCommit();
		}

		verify(passphraseParticipateQuotaRedisService, times(2)).releaseOneSlotForOrder(1L, 3L, 2L, 100L);
		org.junit.jupiter.api.Assertions.assertFalse(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));
	}

	@Test
	void dbFlagWriteFailureDoesNotIncrementRedisAgainOnRetry() {
		OrdersRelActivity rel = consumedRel();
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		org.mockito.Mockito.doThrow(new RuntimeException("db flag write failed"))
				.doReturn(1)
				.when(ordersRelActivityMapper)
				.updateById(rel);
		java.util.concurrent.atomic.AtomicInteger redisIncrements =
				new java.util.concurrent.atomic.AtomicInteger();
		java.util.Set<Long> releasedOrders = new java.util.HashSet<>();
		org.mockito.Mockito.doAnswer(
						invocation -> {
							Long orderId = invocation.getArgument(3);
							if (releasedOrders.add(orderId)) {
								redisIncrements.incrementAndGet();
							}
							return null;
						})
				.when(passphraseParticipateQuotaRedisService)
				.releaseOneSlotForOrder(1L, 3L, 2L, 100L);

		TransactionSynchronizationManager.initSynchronization();
		service.releaseQuotaOnCancel(rel);
		try {
			for (TransactionSynchronization synchronization :
					TransactionSynchronizationManager.getSynchronizations()) {
				synchronization.afterCommit();
			}
		} catch (RuntimeException ignored) {
			// Redis released, DB flag write failed
		}

		org.junit.jupiter.api.Assertions.assertEquals(1, redisIncrements.get());
		rel.setParticipateQuotaOrderConsumed(true);

		TransactionSynchronizationManager.clearSynchronization();
		TransactionSynchronizationManager.initSynchronization();
		service.releaseQuotaOnCancel(rel);
		for (TransactionSynchronization synchronization :
				TransactionSynchronizationManager.getSynchronizations()) {
			synchronization.afterCommit();
		}

		org.junit.jupiter.api.Assertions.assertEquals(1, redisIncrements.get());
		org.junit.jupiter.api.Assertions.assertFalse(Boolean.TRUE.equals(rel.getParticipateQuotaOrderConsumed()));
		verify(ordersRelActivityMapper, times(2)).updateById(rel);
	}

	private static OrdersRelActivity consumedRel() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setParticipateQuotaOrderConsumed(true);
		return rel;
	}
}
