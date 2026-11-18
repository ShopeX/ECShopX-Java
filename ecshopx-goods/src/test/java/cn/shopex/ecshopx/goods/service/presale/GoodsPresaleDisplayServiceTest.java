package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10967 / F-100/101/105/205 预售展示数据。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleDisplayServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;
	private static final int NOW = 1_800_000_000;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;

	@Mock ItemsRepository itemsRepository;

	GoodsPresaleDisplayService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleDisplayService(presaleConfigRepository, itemsRepository);
	}

	private GoodsPresaleConfig activeDepositConfig() {
		GoodsPresaleConfig c = new GoodsPresaleConfig();
		c.setCompanyId(COMPANY_ID);
		c.setGoodsId(GOODS_ID);
		c.setEnabled(true);
		c.setEndStatus("running");
		c.setPresaleType("deposit");
		c.setDepositMode("ratio");
		c.setDepositRatio(20);
		c.setDepositStart(NOW - 3600);
		c.setDepositEnd(NOW + 86400);
		c.setTailStart(NOW + 90000);
		c.setTailEnd(NOW + 172800);
		c.setShipRule("tail_days");
		c.setShipDays(3);
		c.setDepositRefundable(false);
		return c;
	}

	private Items sku(long itemId, int presaleStock) {
		return sku(itemId, presaleStock, 20000);
	}

	private Items sku(long itemId, int presaleStock, int priceFen) {
		Items it = new Items();
		it.setItemId(itemId);
		it.setPresaleStock(presaleStock);
		it.setPrice(priceFen);
		return it;
	}

	/** C 端列表行嵌入 presale 与顶层 is_presale。 */
	@Test
	void applyPresaleToListRowsEmbedsPresaleObject() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10)));

		Map<String, Object> row = new java.util.LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		service.applyPresaleToListRows(COMPANY_ID, List.of(row), NOW, (c, r) -> GOODS_ID);

		assertThat(row).containsEntry("is_presale", true).containsKey("presale");
		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) row.get("presale");
		assertThat(presale).containsEntry("presale_stock_total", 10L);
	}

	/** F-100：列表返回预售标识、窗口、库存合计；非进行中预售不出现在结果。 */
	@Test
	void listDisplayReturnsActiveOnlyWithStockTotal() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 100), sku(3002L, 50)));

		List<Map<String, Object>> list = service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW);

		assertThat(list).hasSize(1);
		assertThat(list.get(0)).containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_stock_total", 150L)
				.containsEntry("presale_status", "in_progress")
				.containsEntry("buyable", true);

		GoodsPresaleConfig ended = activeDepositConfig();
		ended.setEndStatus("ended");
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(ended);
		assertThat(service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW)).isEmpty();
	}

	/** F-101/205：详情返回每 SKU 预售库存与可售状态；库存不足给预售库存原因。 */
	@Test
	void detailDisplayComputesPerSkuPurchasability() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 5)));

		Map<String, Object> view = service.displayForGoods(
				COMPANY_ID, GOODS_ID, NOW, Map.of(3001L, 8));

		// 派生字段（契约 PresaleDetail 对齐）
		assertThat(view.get("presale_status")).isEqualTo("in_progress");
		assertThat(((Number) view.get("presale_sale_start")).longValue()).isEqualTo(NOW - 3600L);
		assertThat(((Number) view.get("presale_end")).longValue()).isEqualTo(NOW + 86400L);
		assertThat(view.get("buyable")).isEqualTo(true); // 商品级可购性：窗口内且库存>0（本次请购数余量见 skus.purchasable_qty）

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> skus = (List<Map<String, Object>>) view.get("spec_items");
		assertThat(skus.get(0)).containsEntry("presale_stock", 5)
				.containsEntry("purchasable", false)
				.containsEntry("reason", "预售库存不足");
	}

	/** F-101：详情与列表输出应付拆分（分），与 PresaleNodeMath 无优惠口径一致。 */
	@Test
	void detailAndListExposePresalePayableFees() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10, 20000), sku(3002L, 5, 30000)));

		Map<String, Object> view = service.displayForGoods(COMPANY_ID, GOODS_ID, NOW, null, 3002L);
		assertThat(view).containsEntry("presale_item_payable", 30000)
				.containsEntry("presale_deposit_fee", 6000)
				.containsEntry("presale_tail_fee", 24000);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> specItems = (List<Map<String, Object>>) view.get("spec_items");
		assertThat(specItems.get(0)).containsEntry("presale_deposit_fee", 4000);
		assertThat(specItems.get(1)).containsEntry("presale_deposit_fee", 6000);

		List<Map<String, Object>> list = service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW);
		assertThat(list.get(0)).containsEntry("presale_deposit_fee", 4000);
	}

	/** F-105：退款说明按定金可退配置输出。 */
	@Test
	void refundNoteFollowsDepositRefundable() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of());

		Map<String, Object> view = service.displayForGoods(COMPANY_ID, GOODS_ID, NOW, null);
		assertThat((String) view.get("refund_note")).contains("定金不可退");

		GoodsPresaleConfig refundable = activeDepositConfig();
		refundable.setDepositRefundable(true);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(refundable);
		view = service.displayForGoods(COMPANY_ID, GOODS_ID, NOW, null);
		assertThat((String) view.get("refund_note")).contains("定金可退");
	}
}
