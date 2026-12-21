package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrderFullCancelItemStoreRestoreServiceTest {

	@Mock cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService orderCancelResourceReleaseService;

	private NormalOrderFullCancelItemStoreRestoreService service;

	@BeforeEach
	void setUp() {
		service = new NormalOrderFullCancelItemStoreRestoreService(orderCancelResourceReleaseService);
	}

	@Test
	void restoreOnCancelSuccess_delegatesToReleaseService() {
		service.restoreOnCancelSuccess(1L, 100L, 0L);
		verify(orderCancelResourceReleaseService).cancelRemainingAndRelease(1L, 100L, 0L);
	}

	@Test
	void restoreRemainingUnshippedItemsOnCancelSuccess_delegatesToReleaseService() {
		service.restoreRemainingUnshippedItemsOnCancelSuccess(1L, 100L);
		verify(orderCancelResourceReleaseService).cancelRemainingAndRelease(1L, 100L, 0L);
	}

	@Test
	void restorePlatformSelfItemsOnCancelSuccess_delegatesToReleaseService() {
		service.restorePlatformSelfItemsOnCancelSuccess(1L, 100L);
		verify(orderCancelResourceReleaseService).cancelPlatformSelfRemainingAndRelease(1L, 100L);
	}
}
