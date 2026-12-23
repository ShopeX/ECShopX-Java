package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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

	@Mock SupplierItemsRepository supplierItemsRepository;

	@Mock OperatorCartCompanyProductModelReader productModelReader;

	GoodsPresaleDisplayService service;
	private PresaleSkuStockResolver presaleSkuStockResolver;

	@BeforeEach
	void setUp() {
		when(productModelReader.getProductModel(COMPANY_ID)).thenReturn("platform");
		presaleSkuStockResolver = new PresaleSkuStockResolver(supplierItemsRepository);
		service =
				new GoodsPresaleDisplayService(
						presaleConfigRepository,
						itemsRepository,
						supplierItemsRepository,
						productModelReader,
						presaleSkuStockResolver);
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

	/** 预售不享受会员价：挂载 is_presale 后清掉 member_price / vip 引导价。 */
	@Test
	void applyPresaleToListRowsClearsMemberPriceDisplay() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10)));

		Map<String, Object> row = new java.util.LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		row.put("member_price", 8800);
		row.put("vip_price", 8000);
		row.put("svip_price", 7500);
		row.put("member_grade_name", "金卡");
		service.applyPresaleToListRows(COMPANY_ID, List.of(row), NOW, (c, r) -> GOODS_ID);

		assertThat(row)
				.containsEntry("is_presale", true)
				.containsEntry("member_grade_name", "金卡")
				.doesNotContainKeys("member_price", "vip_price", "svip_price", "member_discount");
	}

	@Test
	void applyPresaleToDetailClearsMemberPriceOnRootAndSpecItems() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10)));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3001L);
		detail.put("nospec", true);
		detail.put("member_price", 8800);
		detail.put("vip_price", 8000);
		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("is_presale", true);
		assertThat(detail).doesNotContainKeys("member_price", "vip_price");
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

	/** F-101/205：多规格合并根 spec_items，按购买数量计算可售态。 */
	@Test
	void detailDisplayComputesPerSkuPurchasability() {
		GoodsPresaleConfig config = activeDepositConfig();
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(config);
		List<Items> skus = List.of(sku(3001L, 5));
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(skus);

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("nospec", false);
		Map<String, Object> specRow = new LinkedHashMap<>();
		specRow.put("item_id", 3001L);
		specRow.put("store", 999);
		detail.put("spec_items", List.of(specRow));

		service.mergePresaleFieldsIntoDetailSpecItems(COMPANY_ID, detail, skus, config, Map.of(3001L, 8));

		assertThat(specRow).containsEntry("presale_stock", 5)
				.containsEntry("store", 999)
				.containsEntry("purchasable", false)
				.containsEntry("reason", "预售库存不足");
	}

	/** standard 云店：预售拆分跟门店合并价，不走总部 items.price。 */
	@Test
	void applyPresaleToDetailUsesStorePriceForStandardDistributor() {
		when(productModelReader.getProductModel(COMPANY_ID)).thenReturn("standard");
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10, 200)));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3001L);
		detail.put("nospec", true);
		detail.put("distributor_id", 129L);
		detail.put("price", 300);
		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_item_payable", 300)
				.containsEntry("presale_deposit_fee", 60)
				.containsEntry("presale_tail_fee", 240);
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
		assertThat(view).doesNotContainKey("spec_items");

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3002L);
		detail.put("nospec", false);
		List<Map<String, Object>> specRows = new ArrayList<>();
		specRows.add(new LinkedHashMap<>(Map.of("item_id", 3001L)));
		specRows.add(new LinkedHashMap<>(Map.of("item_id", 3002L)));
		detail.put("spec_items", specRows);
		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).doesNotContainKey("spec_items");
		assertThat(specRows.get(0)).containsEntry("presale_deposit_fee", 4000);
		assertThat(specRows.get(1)).containsEntry("presale_deposit_fee", 6000);

		List<Map<String, Object>> list = service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW);
		assertThat(list.get(0)).containsEntry("presale_deposit_fee", 4000);
	}

	/** F-101：单规格 presale_stock 在 presale 外层。 */
	@Test
	void applyPresaleToDetailSingleSpecPutsStockOnPresaleRoot() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 12)));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3001L);
		detail.put("nospec", true);
		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_stock", 12).doesNotContainKey("spec_items");
	}

	@Test
	void applyPresaleToDetailSingleSpecPutsFrozenOnPresaleRoot() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		Items sku = sku(3001L, 12);
		sku.setPresaleStockFrozen(4);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of(sku));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3001L);
		detail.put("nospec", true);
		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_stock", 12).containsEntry("presale_stock_frozen", 4);
	}

	/** 定金窗已过、尾款未过：仍返回预售字段，但不可买。 */
	@Test
	void depositEndedTailOpenStillShowsPresaleButNotBuyable() {
		GoodsPresaleConfig config = activeDepositConfig();
		config.setDepositStart(NOW - 10_000);
		config.setDepositEnd(NOW - 100);
		config.setTailStart(NOW - 50);
		config.setTailEnd(NOW + 10_000);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(config);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L, 10)));

		Map<String, Object> view = service.displayForGoods(COMPANY_ID, GOODS_ID, NOW, null);
		assertThat(view)
				.containsEntry("is_presale", true)
				.containsEntry("presale_status", "ended")
				.containsEntry("buyable", false)
				.containsEntry("buyable_reason", "预售已结束")
				.containsKey("deposit_end")
				.containsKey("tail_end");

		List<Map<String, Object>> list = service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW);
		assertThat(list).hasSize(1);
		assertThat(list.get(0)).containsEntry("is_presale", true).containsEntry("buyable", false);
	}

	/** 尾款截止后：不再作为预售展示。 */
	@Test
	void afterTailEndHidesPresaleDisplay() {
		GoodsPresaleConfig config = activeDepositConfig();
		config.setDepositEnd(NOW - 200);
		config.setTailEnd(NOW - 1);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(config);

		assertThat(service.displayForGoods(COMPANY_ID, GOODS_ID, NOW, null)).containsEntry("is_presale", false);
		assertThat(service.displayForGoodsList(COMPANY_ID, List.of(GOODS_ID), NOW)).isEmpty();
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

	/** ECX-11637：goods 维度无 SKU 列表时按 spec_items 加载，并写入应付与库存。 */
	@Test
	void applyPresaleToDetail_loadsSkusFromSpecItemsWhenGoodsListEmpty() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of());
		when(itemsRepository.getByItemIdAndCompany(3001L, COMPANY_ID)).thenReturn(sku(3001L, 5, 10000));
		when(itemsRepository.getByItemIdAndCompany(3002L, COMPANY_ID)).thenReturn(sku(3002L, 3, 12000));

		List<Map<String, Object>> specItems = new ArrayList<>();
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 3001L)));
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 3002L)));
		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("nospec", false);
		detail.put("spec_items", specItems);

		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		assertThat(specItems.get(0)).containsEntry("presale_stock", 5).containsKey("presale_deposit_fee");
		assertThat(specItems.get(1)).containsEntry("presale_stock", 3).containsKey("presale_tail_fee");
		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_stock_total", 8L);
	}

	/** ECX-11637：平台 items.presale_stock 未同步时回落 supplier_items；BBC 与 B2C 同源清除会员价。 */
	@Test
	void applyPresaleToDetail_supplierPresaleStockFallbackAndClearsMemberPrice() {
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(activeDepositConfig());
		Items platformSku = sku(3001L, 0, 10000);
		platformSku.setPresaleStock(null);
		platformSku.setSupplierItemId(499);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of(platformSku));
		SupplierItems supplierSku = new SupplierItems();
		supplierSku.setPresaleStock(0);
		when(supplierItemsRepository.getByItemIdAndCompany(499L, COMPANY_ID)).thenReturn(supplierSku);

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("item_id", 3001L);
		detail.put("nospec", true);
		detail.put("member_price", 8800);
		detail.put("vip_price", 8000);
		detail.put("member_grade_name", "金卡");

		service.applyPresaleToDetail(COMPANY_ID, GOODS_ID, NOW, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_stock", 0).containsKey("presale_deposit_fee");
		assertThat(detail)
				.containsEntry("member_grade_name", "金卡")
				.doesNotContainKeys("member_price", "vip_price");
	}
}
