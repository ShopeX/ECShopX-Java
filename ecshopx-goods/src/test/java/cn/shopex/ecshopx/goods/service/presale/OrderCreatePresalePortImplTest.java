package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderPrepareParams;
import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10797 / F-103 预售下单准备（窗口/会员/限购/库存/快照）。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderCreatePresalePortImplTest {

	private static final long COMPANY_ID = 1001L;
	private static final long USER_ID = 9L;
	private static final long GOODS_ID = 2002L;
	private static final long ITEM_A = 3001L;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;

	@Mock GoodsPresaleStockService stockService;

	@Mock GoodsPresaleMemberGradeChecker memberGradeChecker;

	@Mock PresaleLimitReservationPort limitReservationPort;

	@Mock ItemsRepository itemsRepository;

	@Mock OperatorCartCompanyProductModelReader productModelReader;

	@Mock DistributorItemsRepository distributorItemsRepository;

	OrderCreatePresalePortImpl service;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		when(productModelReader.getProductModel(COMPANY_ID)).thenReturn("platform");
		service = new OrderCreatePresalePortImpl(
				presaleConfigRepository,
				stockService,
				memberGradeChecker,
				limitReservationPort,
				itemsRepository,
				productModelReader,
				distributorItemsRepository,
				objectMapper);
	}

	/** 定金比例预售配置（窗口覆盖当前时间）。 */
	private GoodsPresaleConfig depositConfig(int start, int end) {
		GoodsPresaleConfig c = new GoodsPresaleConfig();
		c.setId(88L);
		c.setCompanyId(COMPANY_ID);
		c.setGoodsId(GOODS_ID);
		c.setEnabled(true);
		c.setEndStatus("running");
		c.setPresaleType("deposit");
		c.setDepositMode("ratio");
		c.setDepositRatio(20);
		c.setDepositStart(start);
		c.setDepositEnd(end);
		c.setTailStart(end + 3600);
		c.setTailEnd(end + 86400);
		return c;
	}

	private void mockSku(long price) {
		Items sku = new Items();
		sku.setItemId(ITEM_A);
		sku.setPrice((int) price);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku));
	}

	private PresaleOrderPrepareParams params(int qty) {
		return new PresaleOrderPrepareParams(COMPANY_ID, USER_ID, GOODS_ID, Map.of(ITEM_A, qty), "9000001");
	}

	/** AC-005：窗口未开始时拒单并返回开始时间。 */
	@Test
	void rejectsBeforeWindowStartsWithStartTime() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now + 3600, now + 86400);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		mockSku(10000);

		assertThatThrownBy(() -> service.preparePresaleOrder(params(1)))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("开始时间 epoch=" + (now + 3600));
		verify(stockService, never()).tryDecrease(anyLong(), anyInt());
	}

	/** AC-005：窗口已截止时拒单。 */
	@Test
	void rejectsAfterWindowEnd() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 86400, now - 3600);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		mockSku(10000);

		assertThatThrownBy(() -> service.preparePresaleOrder(params(1)))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("已截止");
	}

	/** 会员等级不符时拒单（special_user_only）。 */
	@Test
	void rejectsWhenMemberGradeNotMatched() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		c.setSpecialUserOnly(true);
		c.setGradeIds("[101]");
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		when(memberGradeChecker.userInGrades(eq(COMPANY_ID), eq(USER_ID), any())).thenReturn(false);
		mockSku(10000);

		assertThatThrownBy(() -> service.preparePresaleOrder(params(1)))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("会员等级");
	}

	/** 限购资格独立校验：请求量超过剩余可购时拒单，不扣库存。 */
	@Test
	void rejectsWhenLimitExceeded() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		c.setLimitEnabled(true);
		c.setLimitNum(5);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		org.mockito.Mockito.doThrow(new ResourceException("超过限购数量，剩余可购 1"))
				.when(limitReservationPort)
				.ensureWithinLimit(COMPANY_ID, USER_ID, GOODS_ID, 5, 2);
		mockSku(10000);

		assertThatThrownBy(() -> service.preparePresaleOrder(params(2)))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("超过限购数量");
		verify(stockService, never()).tryDecrease(anyLong(), anyInt());
	}

	/** AC-004：多 SKU 部分扣减失败时回滚已扣部分。 */
	@Test
	void rollsBackEarlierDecreasesWhenLaterSkuFails() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		Items a = new Items();
		a.setItemId(ITEM_A);
		a.setPrice(10000);
		Items b = new Items();
		b.setItemId(3002L);
		b.setPrice(20000);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of(a, b));
		when(stockService.tryDecrease(ITEM_A, 1)).thenReturn(true);
		when(stockService.tryDecrease(3002L, 1)).thenReturn(false);

		Map<Long, Integer> qty = new HashMap<>();
		qty.put(ITEM_A, 1);
		qty.put(3002L, 1);

		assertThatThrownBy(() -> service.preparePresaleOrder(
						new PresaleOrderPrepareParams(COMPANY_ID, USER_ID, GOODS_ID, qty, "9000002")))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售库存不足");

		verify(stockService).release(ITEM_A, 1);
		verify(stockService, never()).release(3002L, 1);
	}

	/** AC-001/002：成功创建准备结果，金额按比例拆分（D=floor(总额×20%)），快照含规则与 SKU 明细。 */
	@Test
	void preparesContextWithSnapshotAndAmounts() throws Exception {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		when(limitReservationPort.sumActiveQty(COMPANY_ID, USER_ID, GOODS_ID)).thenReturn(0L);
		when(stockService.tryDecrease(eq(ITEM_A), anyInt())).thenReturn(true);
		mockSku(12345);

		PresaleOrderContext ctx = service.preparePresaleOrder(params(3));

		assertThat(ctx.presaleType()).isEqualTo("deposit");
		// 12345 × 3 = 37035；D = floor(37035 × 20 / 100) = 7407
		assertThat(ctx.itemTotalFee()).isEqualTo(37035);
		assertThat(ctx.depositAmount()).isEqualTo(7407);
		assertThat(ctx.tailAmount()).isEqualTo(29628);
		assertThat(ctx.tailPayDeadline()).isEqualTo(now + 172800);
		assertThat(ctx.windowStart()).isEqualTo(now - 3600L);
		assertThat(ctx.limitRemain()).isNull();
		assertThat(ctx.snapshotJson()).contains("\"presale_type\":\"deposit\"").contains("\"item_id\":" + ITEM_A);
		verify(stockService).tryDecrease(ITEM_A, 3);
	}

	/** 按金额模式：D=固定金额，T=总额-D。 */
	@Test
	void amountModeUsesFixedDeposit() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		c.setDepositMode("amount");
		c.setDepositAmount(500);
		c.setDepositRatio(null);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		when(limitReservationPort.sumActiveQty(COMPANY_ID, USER_ID, GOODS_ID)).thenReturn(0L);
		when(stockService.tryDecrease(eq(ITEM_A), anyInt())).thenReturn(true);
		mockSku(10000);

		PresaleOrderContext ctx = service.preparePresaleOrder(params(1));

		assertThat(ctx.depositAmount()).isEqualTo(500);
		assertThat(ctx.tailAmount()).isEqualTo(9500);
	}

	@Test
	void standardDistributorUsesStorePriceForPresaleAmounts() {
		int now = (int) java.time.Instant.now().getEpochSecond();
		GoodsPresaleConfig c = depositConfig(now - 3600, now + 86400);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(c);
		when(limitReservationPort.sumActiveQty(COMPANY_ID, USER_ID, GOODS_ID)).thenReturn(0L);
		when(stockService.tryDecrease(eq(ITEM_A), anyInt())).thenReturn(true);
		when(productModelReader.getProductModel(COMPANY_ID)).thenReturn("standard");
		mockSku(200);
		DistributorItems di = new DistributorItems();
		di.setPrice(300L);
		when(distributorItemsRepository.findByDistributorIdAndCompanyIdAndItemId(129L, COMPANY_ID, ITEM_A))
				.thenReturn(Optional.of(di));

		PresaleOrderContext ctx = service.preparePresaleOrder(
				new PresaleOrderPrepareParams(COMPANY_ID, USER_ID, GOODS_ID, Map.of(ITEM_A, 1), "9000003", 129L));

		assertThat(ctx.itemTotalFee()).isEqualTo(300);
		assertThat(ctx.depositAmount()).isEqualTo(60);
		assertThat(ctx.tailAmount()).isEqualTo(240);
	}
}
