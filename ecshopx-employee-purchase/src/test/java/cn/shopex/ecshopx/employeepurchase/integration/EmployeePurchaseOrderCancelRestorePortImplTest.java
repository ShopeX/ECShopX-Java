package cn.shopex.ecshopx.employeepurchase.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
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
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(MockitoExtension.class)
class EmployeePurchaseOrderCancelRestorePortImplTest {

	@Mock private OrderNormalOrderHeaderReadPort orderNormalOrderHeaderReadPort;
	@Mock private OrderNormalOrderItemsReadPort orderNormalOrderItemsReadPort;
	@Mock private OrdersRelActivityMapper ordersRelActivityMapper;
	@Mock private EmployeePurchaseOrderRestoreItemStoreService employeePurchaseOrderRestoreItemStoreService;
	@Mock private EmployeePurchasePrepaidRestoreService employeePurchasePrepaidRestoreService;
	@Mock private EmployeePurchasePassphraseOrderService employeePurchasePassphraseOrderService;

	@InjectMocks private EmployeePurchaseOrderCancelRestorePortImpl port;

	@BeforeEach
	@AfterEach
	void clearTransactionSynchronization() {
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
	void restoreOnOrderCancelIsIdempotentAcrossRequests() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		port.restoreOnOrderCancel(100L, 1L);
		rel.setCancelRestoreDone(true);
		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchaseOrderRestoreItemStoreService, times(1))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		verify(ordersRelActivityMapper, times(1)).updateById(rel);
	}

	@Test
	void restoreOnOrderCancelRetriesWhenPreviousAttemptDidNotFinish() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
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
			// first restore keeps cancel_restore_done false
		}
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
	void failedSecondRestoreStepLeavesDoneFlagFalseAndSuccessRetryDoesNotRestoreTwice() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setPurchaseMode("prepaid_point");
		rel.setPrepaidPayableFee(100);
		rel.setRestoredPrepaidFee(0);
		rel.setCancelRestoreDone(false);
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

		org.junit.jupiter.api.Assertions.assertFalse(Boolean.TRUE.equals(rel.getCancelRestoreDone()));
		verify(ordersRelActivityMapper, never()).updateById(rel);
		verify(employeePurchasePrepaidRestoreService, times(1)).restoreRemainingOrPartial(rel, 0);

		port.restoreOnOrderCancel(100L, 1L);

		org.junit.jupiter.api.Assertions.assertTrue(Boolean.TRUE.equals(rel.getCancelRestoreDone()));
		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchasePrepaidRestoreService, times(2)).restoreRemainingOrPartial(rel, 0);
		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	@Test
	void redisPendingAfterDbRestoreRetriesQuotaReleaseWithoutRepeatingDbRestore() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setPurchaseMode("prepaid_point");
		rel.setCancelRestoreDone(true);
		rel.setParticipateQuotaOrderConsumed(true);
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
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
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
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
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
