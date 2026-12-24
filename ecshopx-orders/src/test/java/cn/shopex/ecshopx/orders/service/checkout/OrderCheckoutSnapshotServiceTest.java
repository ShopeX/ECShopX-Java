package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.OrderCheckoutSnapshotMapper;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutSnapshotServiceTest {

	@Mock private OrderCheckoutSnapshotMapper mapper;
	@Mock private NormalOrderNumericIdService idService;
	@Mock private StringRedisTemplate sharedStringRedisTemplate;
	@Mock private ValueOperations<String, String> valueOps;
	@InjectMocks private OrderCheckoutSnapshotService service;

	@BeforeAll
	static void initSnapshotTable() {
		MybatisConfiguration configuration = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), OrderCheckoutSnapshot.class);
	}

	@BeforeEach
	void stubRedisLock() {
		lenient().when(sharedStringRedisTemplate.opsForValue()).thenReturn(valueOps);
		lenient()
				.when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class)))
				.thenReturn(true);
	}

	@Test
	void lockHeldThenExistingPayingSnapshotReturned() {
		OrderCheckoutSnapshot existing = new OrderCheckoutSnapshot();
		existing.setSnapshotId(11L);
		existing.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any())).thenReturn(List.of(), List.of(existing));
		when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);
		OrderCheckoutSnapshot got = service.createPayingSnapshot(
				1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, "wxpay", 100, 9999999999L, "{}", "{}");
		assertEquals(11L, got.getSnapshotId());
		verify(mapper, never()).insert(any(OrderCheckoutSnapshot.class));
	}

	@Test
	void lockAcquiredRecheckReturnsPayingWithoutInsert() {
		OrderCheckoutSnapshot existing = new OrderCheckoutSnapshot();
		existing.setSnapshotId(11L);
		existing.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any())).thenReturn(List.of(), List.of(existing));
		OrderCheckoutSnapshot got = service.createPayingSnapshot(
				1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, "wxpay", 100, 9999999999L, "{}", "{}");
		assertEquals(11L, got.getSnapshotId());
		verify(mapper, never()).insert(any(OrderCheckoutSnapshot.class));
		verify(idService, never()).generate(2L);
	}

	@Test
	void secondFrontPayReturnsExistingPayingSnapshot() {
		OrderCheckoutSnapshot existing = new OrderCheckoutSnapshot();
		existing.setSnapshotId(11L);
		existing.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any())).thenReturn(List.of(existing));
		OrderCheckoutSnapshot got = service.createPayingSnapshot(
				1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, "wxpay", 100, 9999999999L, "{}", "{}");
		assertEquals(11L, got.getSnapshotId());
	}

	@Test
	void shopadminScopeDoesNotReuseFrontSnapshot() {
		when(mapper.selectList(any())).thenReturn(List.of());
		when(idService.generate(2L)).thenReturn(21L, 22L);
		when(mapper.insert(any(OrderCheckoutSnapshot.class))).thenReturn(1);
		OrderCheckoutSnapshot created = service.createPayingSnapshot(
				1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN, "pos", 100, 9999999999L, "{}", "{}");
		assertEquals(21L, created.getSnapshotId());
		assertEquals(22L, created.getReservedOrderId());
	}

	@Test
	void shopadminCreateUsesProvidedReservedOrderId() {
		when(mapper.selectList(any())).thenReturn(List.of());
		when(idService.generate(2L)).thenReturn(31L);
		when(mapper.insert(any(OrderCheckoutSnapshot.class))).thenReturn(1);
		OrderCheckoutSnapshot created =
				service.createPayingSnapshot(
						1L,
						2L,
						OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN,
						"pos",
						100,
						9999999999L,
						"{}",
						"{}",
						10088L);
		assertEquals(31L, created.getSnapshotId());
		assertEquals(10088L, created.getReservedOrderId());
	}

	@Test
	void paidWaitOrderSnapshotThrowsOnCreate() {
		OrderCheckoutSnapshot waiting = new OrderCheckoutSnapshot();
		waiting.setSnapshotId(12L);
		waiting.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
		when(mapper.selectList(any())).thenReturn(List.of(waiting));
		assertThrows(
				ResourceException.class,
				() -> service.createPayingSnapshot(
						1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, "wxpay", 100, 9999999999L, "{}", "{}"));
		verify(mapper, never()).insert(any(OrderCheckoutSnapshot.class));
	}

	@Test
	void lockContentionRetryFindsPayingAfterDelay() {
		OrderCheckoutSnapshot existing = new OrderCheckoutSnapshot();
		existing.setSnapshotId(11L);
		existing.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any()))
				.thenReturn(List.of(), List.of(), List.of(), List.of(existing));
		when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);
		OrderCheckoutSnapshot got = service.createPayingSnapshot(
				1L, 2L, OrderCheckoutSnapshotStatus.SCOPE_FRONT, "wxpay", 100, 9999999999L, "{}", "{}");
		assertEquals(11L, got.getSnapshotId());
		verify(mapper, never()).insert(any(OrderCheckoutSnapshot.class));
	}

	@Test
	void shopadminRejectsSecondActiveSnapshotForSameMember() {
		OrderCheckoutSnapshot other = new OrderCheckoutSnapshot();
		other.setSnapshotId(99L);
		other.setReservedOrderId(2000L);
		other.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any()))
				.thenReturn(List.of())
				.thenReturn(List.of(other));
		assertThrows(
				ResourceException.class,
				() ->
						service.createOrReuseShopadminPayingSnapshot(
								1L, 2L, 1001L, "pos", 100, 9999999999L, "{}", "{}"));
		verify(mapper, never()).insert(any(OrderCheckoutSnapshot.class));
	}

	@Test
	void findFrontByReservedOrderIdReturnsPayingFrontRow() {
		OrderCheckoutSnapshot paying = new OrderCheckoutSnapshot();
		paying.setSnapshotId(11L);
		paying.setCompanyId(1L);
		paying.setUserId(9L);
		paying.setScope(OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		paying.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		paying.setReservedOrderId(1001L);
		when(mapper.selectList(any())).thenReturn(List.of(paying));
		Optional<OrderCheckoutSnapshot> found = service.findFrontByReservedOrderId(1L, 9L, 1001L);
		assertTrue(found.isPresent());
		assertEquals(11L, found.get().getSnapshotId());
	}

	@Test
	void listPayingReservedOrderIdsReturnsOnlyPayingReservedIds() {
		OrderCheckoutSnapshot paying = new OrderCheckoutSnapshot();
		paying.setReservedOrderId(1001L);
		paying.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any())).thenReturn(List.of(paying));

		assertEquals(List.of(1001L), service.listPayingReservedOrderIds(1L, 9L));
	}

	@Test
	void findFrontPayingReservedOrderIdReturnsFrontPayingReservedId() {
		OrderCheckoutSnapshot paying = new OrderCheckoutSnapshot();
		paying.setScope(OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		paying.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		paying.setReservedOrderId(1001L);
		when(mapper.selectList(any())).thenReturn(List.of(paying));

		assertEquals(1001L, service.findFrontPayingReservedOrderId(1L, 9L));
	}

	@Test
	void findFrontByReservedOrderIdIgnoresShopadminAndOtherUser() {
		OrderCheckoutSnapshot shop = new OrderCheckoutSnapshot();
		shop.setScope(OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN);
		shop.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		shop.setReservedOrderId(1001L);
		shop.setUserId(9L);
		when(mapper.selectList(any())).thenReturn(List.of(shop));
		assertTrue(service.findFrontByReservedOrderId(1L, 9L, 1001L).isEmpty());
	}
}