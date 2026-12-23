package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-10653 管理端详情预售回显与保存报文同形。 */
@ExtendWith(MockitoExtension.class)
class GoodsPresaleAdminDetailEnricherTest {

	private static final long COMPANY_ID = 38L;
	private static final long GOODS_ID = 8230L;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;
	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver;

	private GoodsPresaleAdminDetailEnricher enricher;

	private void stubLookup(long goodsId) {
		when(goodsPresaleConfigGoodsIdResolver.lookupCandidates(eq(COMPANY_ID), anyList()))
				.thenReturn(List.of(List.of(goodsId)));
	}

	@BeforeEach
	void setUp() {
		enricher = new GoodsPresaleAdminDetailEnricher(
				presaleConfigRepository,
				itemsRepository,
				supplierItemsRepository,
				new ObjectMapper(),
				goodsPresaleConfigGoodsIdResolver);
	}

	@Test
	void nospec_putsPresaleStockOnPresaleObject() {
		stubLookup(GOODS_ID);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("full");
		cfg.setFullStart(1);
		cfg.setFullEnd(2);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(cfg);
		Items sku = new Items();
		sku.setItemId(GOODS_ID);
		sku.setPresaleStock(88);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(GOODS_ID), eq(false)))
				.thenReturn(List.of(sku));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("nospec", true);
		detail.put("spec_items", new ArrayList<>());
		enricher.applyToAdminDetail(COMPANY_ID, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("enabled", true).containsEntry("presale_type", "full")
				.containsEntry("presale_stock", 88);
		assertThat(detail.get("spec_items")).isEqualTo(List.of());
	}

	@Test
	void nospec_putsPresaleStockFrozenOnPresaleObject() {
		stubLookup(GOODS_ID);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("full");
		cfg.setFullStart(1);
		cfg.setFullEnd(2);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(cfg);
		Items sku = new Items();
		sku.setItemId(GOODS_ID);
		sku.setPresaleStock(88);
		sku.setPresaleStockFrozen(11);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(GOODS_ID), eq(false)))
				.thenReturn(List.of(sku));

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("nospec", true);
		detail.put("spec_items", new ArrayList<>());
		enricher.applyToAdminDetail(COMPANY_ID, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("presale_stock", 88).containsEntry("presale_stock_frozen", 11);
	}

	@Test
	void multiSpec_putsPresaleStockOnSpecItemsRows() {
		stubLookup(GOODS_ID);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("deposit");
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(cfg);
		Items a = new Items();
		a.setItemId(100L);
		a.setPresaleStock(10);
		Items b = new Items();
		b.setItemId(101L);
		b.setPresaleStock(20);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(GOODS_ID), eq(false)))
				.thenReturn(List.of(a, b));

		List<Map<String, Object>> specItems = new ArrayList<>();
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 100L, "price", 1)));
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 101L, "price", 2)));
		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("nospec", false);
		detail.put("spec_items", specItems);

		enricher.applyToAdminDetail(COMPANY_ID, detail);

		assertThat(specItems.get(0)).containsEntry("presale_stock", 10);
		assertThat(specItems.get(1)).containsEntry("presale_stock", 20);
		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).doesNotContainKey("presale_stock");
	}

	@Test
	void supplierDetail_usesSupplierItemsPresaleStockOnSpecRows() {
		stubLookup(GOODS_ID);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("full");
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(cfg);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(GOODS_ID), eq(false))).thenReturn(List.of());

		SupplierItems skuA = new SupplierItems();
		skuA.setItemId(499L);
		skuA.setPresaleStock(1);
		SupplierItems skuB = new SupplierItems();
		skuB.setItemId(500L);
		skuB.setPresaleStock(2);
		when(supplierItemsRepository.getByItemIdAndCompany(499L, COMPANY_ID)).thenReturn(skuA);
		when(supplierItemsRepository.getByItemIdAndCompany(500L, COMPANY_ID)).thenReturn(skuB);

		List<Map<String, Object>> specItems = new ArrayList<>();
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 499L)));
		specItems.add(new LinkedHashMap<>(Map.of("item_id", 500L)));
		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("data_source", "supplier_goods");
		detail.put("nospec", false);
		detail.put("spec_items", specItems);

		enricher.applyToAdminDetail(COMPANY_ID, detail);

		assertThat(specItems.get(0)).containsEntry("presale_stock", 1);
		assertThat(specItems.get(1)).containsEntry("presale_stock", 2);
	}

	@Test
	void supplierDetailResolvesConfigOnGoodsIdWhenOnlyItemIdPresent() {
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("full");
		long supplierGoodsId = 7101L;
		stubLookup(supplierGoodsId);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, supplierGoodsId)).thenReturn(cfg);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(supplierGoodsId), eq(false)))
				.thenReturn(List.of());

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("item_id", supplierGoodsId);
		detail.put("goods_id", supplierGoodsId);
		detail.put("data_source", "supplier_goods");
		detail.put("nospec", false);
		detail.put("spec_items", List.of(new LinkedHashMap<>(Map.of("item_id", supplierGoodsId))));
		enricher.applyToAdminDetail(COMPANY_ID, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("enabled", true).containsEntry("presale_type", "full");
	}

	@Test
	void noConfig_returnsEnabledFalse() {
		stubLookup(GOODS_ID);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(null);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(GOODS_ID), eq(false)))
				.thenReturn(List.of());

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", GOODS_ID);
		detail.put("nospec", true);
		enricher.applyToAdminDetail(COMPANY_ID, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("enabled", false);
	}

	@Test
	void poolSupplierItem_resolvesConfigViaSupplierItemIdBridge() {
		long supplierSpuGoodsId = 7101L;
		long platformGoodsId = 10665L;
		when(goodsPresaleConfigGoodsIdResolver.lookupCandidates(eq(COMPANY_ID), anyList()))
				.thenReturn(List.of(List.of(platformGoodsId, 10665L, supplierSpuGoodsId)));
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setEnabled(true);
		cfg.setPresaleType("full");
		cfg.setGoodsId(supplierSpuGoodsId);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, platformGoodsId)).thenReturn(null);
		when(presaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, supplierSpuGoodsId)).thenReturn(cfg);
		when(itemsRepository.listByCompanyIdAndGoodsId(eq(COMPANY_ID), eq(platformGoodsId), eq(false)))
				.thenReturn(List.of());

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", platformGoodsId);
		detail.put("item_id", platformGoodsId);
		detail.put("supplier_item_id", 499L);
		detail.put("item_holder", "supplier");
		detail.put("nospec", true);
		enricher.applyToAdminDetail(COMPANY_ID, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> presale = (Map<String, Object>) detail.get("presale");
		assertThat(presale).containsEntry("enabled", true).containsEntry("presale_type", "full");
	}
}
