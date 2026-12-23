package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsAttrListRepository;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-10822 / F-205 SKU 预售库存服务。 */
@ExtendWith(MockitoExtension.class)
class GoodsPresaleStockServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock SupplierItemsAttrListRepository supplierItemsAttrListRepository;
	@Mock GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver;

	@Mock cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	GoodsPresaleStockService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleStockService(
				itemsRepository,
				supplierItemsRepository,
				supplierItemsAttrListRepository,
				supplierEndTargetResolver,
				goodsSearchIndexDirtyFanout);
	}

	/** F-205 AC-003：负数、超上限、缺失值都拒绝。 */
	@Test
	void saveStocksRejectsOutOfRange() {
		for (Integer bad : new Integer[] {-1, 1_000_000, null}) {
			Map<Long, Integer> stocks = new HashMap<>();
			stocks.put(1L, bad);

			assertThatThrownBy(() -> service.saveStocks(COMPANY_ID, GOODS_ID, stocks))
					.isInstanceOf(ResourceException.class)
					.hasMessageContaining("请输入 0-999999 的预售库存");
		}
	}

	/** F-205：enabled=true 时全量必传，SKU 未覆盖全部时拒绝。 */
	@Test
	void saveStocksRejectsPartialSkuCoverage() {
		when(itemsRepository.listItemIdsByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(List.of(1L, 2L));

		Map<Long, Integer> stocks = Map.of(1L, 100);

		assertThatThrownBy(() -> service.saveStocks(COMPANY_ID, GOODS_ID, stocks))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("全部 SKU");
	}

	/** 覆盖全部 SKU 时逐个保存（含 0 库存）。 */
	@Test
	void saveStocksSavesAll() {
		when(itemsRepository.listItemIdsByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(List.of(1L, 2L));

		Map<Long, Integer> stocks = new HashMap<>();
		stocks.put(1L, 100);
		stocks.put(2L, 0);
		service.saveStocks(COMPANY_ID, GOODS_ID, stocks);

		verify(itemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 1L, 100);
		verify(itemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 2L, 0);
	}

	/** AC-005：扣减委托仓储条件原子更新。 */
	@Test
	void tryDecreaseDelegatesToRepository() {
		when(itemsRepository.decreasePresaleStock(9L, 3)).thenReturn(false);
		assertThat(service.tryDecrease(9L, 3)).isFalse();

		when(itemsRepository.decreasePresaleStock(9L, 2)).thenReturn(true);
		assertThat(service.tryDecrease(9L, 2)).isTrue();
	}

	/** 释放委托仓储回补。 */
	@Test
	void releaseDelegatesToRepository() {
		when(itemsRepository.increasePresaleStock(9L, 2)).thenReturn(1);

		assertThat(service.release(9L, 2)).isEqualTo(1);
	}

	@Test
	void saveStocksFromGoodsSave_supplierWritesSupplierItemsPresaleStock() {
		SupplierItems a = new SupplierItems();
		a.setItemId(499L);
		SupplierItems b = new SupplierItems();
		b.setItemId(500L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID)).thenReturn(List.of(a, b));
		when(supplierItemsAttrListRepository.listByCompanyItemIdsAndAttributeType(
						eq(COMPANY_ID), eq(List.of(499L, 500L)), eq("item_spec")))
				.thenReturn(List.of());
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(eq(COMPANY_ID), eq(List.of(499L))))
				.thenReturn(List.of());

		Map<String, Object> presale = Map.of("enabled", true);
		String specItemsJson =
				"[{\"item_id\":499,\"presale_stock\":1},{\"item_id\":500,\"presale_stock\":2}]";
		Map<String, Object> merged = Map.of(
				"spec_items", specItemsJson,
				"operator_type", "supplier");

		int n = service.saveStocksFromGoodsSave(COMPANY_ID, GOODS_ID, presale, merged);

		assertThat(n).isEqualTo(2);
		verify(supplierItemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 499L, 1);
		verify(supplierItemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 500L, 2);
	}

	/** 供应商新建多规格：报文仅有 sku_id、无 item_id 时仍能落 presale_stock（与创建顺序一致）。 */
	@Test
	void saveStocksFromGoodsSave_supplierCreateMultiSpecWithoutItemId() {
		SupplierItems sku = new SupplierItems();
		sku.setItemId(901L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID)).thenReturn(List.of(sku));
		when(supplierItemsAttrListRepository.listByCompanyItemIdsAndAttributeType(
						eq(COMPANY_ID), eq(List.of(901L)), eq("item_spec")))
				.thenReturn(List.of());
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(eq(COMPANY_ID), eq(List.of(901L))))
				.thenReturn(List.of());

		Map<String, Object> presale = Map.of("enabled", true);
		String specItemsJson =
				"[{\"sku_id\":\"1591_1611\",\"presale_stock\":10,"
						+ "\"item_spec\":[{\"spec_id\":988,\"spec_value_id\":1591},{\"spec_id\":994,\"spec_value_id\":1611}]}]";
		Map<String, Object> merged = Map.of("spec_items", specItemsJson, "operator_type", "supplier");

		int n = service.saveStocksFromGoodsSave(COMPANY_ID, GOODS_ID, presale, merged);

		assertThat(n).isEqualTo(1);
		verify(supplierItemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 901L, 10);
	}

	/** 供应商新建单规格：无 item_id 时回落到 goods 下唯一 SKU。 */
	@Test
	void saveStocksFromGoodsSave_supplierCreateSingleSpecWithoutItemId() {
		SupplierItems sku = new SupplierItems();
		sku.setItemId(902L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID)).thenReturn(List.of(sku));
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(eq(COMPANY_ID), eq(List.of(902L))))
				.thenReturn(List.of());

		Map<String, Object> presale = Map.of("enabled", true, "presale_stock", 7);
		Map<String, Object> merged = Map.of("operator_type", "supplier");

		int n = service.saveStocksFromGoodsSave(COMPANY_ID, GOODS_ID, presale, merged);

		assertThat(n).isEqualTo(1);
		verify(supplierItemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 902L, 7);
	}

	/** 商品保存：spec_items 为 JSON 字符串时仍能读出 presale_stock 并落库。 */
	@Test
	void saveStocksFromGoodsSaveParsesSpecItemsString() {
		Items sku = new Items();
		sku.setItemId(8240L);
		sku.setItemBn("KC26111200000003");
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of(sku));

		Map<String, Object> presale = Map.of("enabled", true);
		String specItemsJson =
				"[{\"item_id\":8240,\"item_bn\":\"KC26111200000003\",\"presale_stock\":10}]";
		Map<String, Object> merged = Map.of("spec_items", specItemsJson);

		int n = service.saveStocksFromGoodsSave(COMPANY_ID, GOODS_ID, presale, merged);

		assertThat(n).isEqualTo(1);
		verify(itemsRepository).updatePresaleStockByCompanyAndItem(COMPANY_ID, 8240L, 10);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(COMPANY_ID, 8240L);
	}

	@Test
	void releasePresaleStock_schedulesSearchIndexUpsert() {
		Items sku = new Items();
		sku.setItemId(9L);
		sku.setCompanyId(COMPANY_ID);
		sku.setDefaultItemId(9L);
		when(itemsRepository.increasePresaleStock(9L, 2)).thenReturn(1);
		when(itemsRepository.findByItemId(9L)).thenReturn(sku);

		assertThat(service.release(9L, 2)).isEqualTo(1);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(COMPANY_ID, 9L);
	}

	@Test
	void clearByGoods_schedulesSearchIndexUpsert() {
		when(itemsRepository.clearPresaleStockByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(2);
		when(supplierEndTargetResolver.resolveSupplierItemIds(COMPANY_ID, GOODS_ID)).thenReturn(List.of(11L, 12L));
		when(supplierItemsRepository.clearPresaleStockByCompanyAndItemIds(COMPANY_ID, List.of(11L, 12L)))
				.thenReturn(3);
		Items sku = new Items();
		sku.setItemId(8240L);
		sku.setDefaultItemId(8240L);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false)).thenReturn(List.of(sku));

		assertThat(service.clearByGoods(COMPANY_ID, GOODS_ID)).isEqualTo(5);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(COMPANY_ID, 8240L);
	}

	/** AC-006：清零委托仓储按商品清零。 */
	@Test
	void clearByGoodsDelegatesToRepository() {
		when(itemsRepository.clearPresaleStockByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(2);
		when(supplierEndTargetResolver.resolveSupplierItemIds(COMPANY_ID, GOODS_ID)).thenReturn(List.of(11L, 12L));
		when(supplierItemsRepository.clearPresaleStockByCompanyAndItemIds(COMPANY_ID, List.of(11L, 12L)))
				.thenReturn(3);

		assertThat(service.clearByGoods(COMPANY_ID, GOODS_ID)).isEqualTo(5);
		verify(supplierItemsRepository).clearPresaleStockByCompanyAndItemIds(COMPANY_ID, List.of(11L, 12L));
	}
}
