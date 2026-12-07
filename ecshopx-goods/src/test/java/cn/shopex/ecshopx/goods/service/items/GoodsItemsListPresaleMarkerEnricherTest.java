package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigGoodsIdResolver;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsItemsListPresaleMarkerEnricherTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;

	GoodsItemsListPresaleMarkerEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher = new GoodsItemsListPresaleMarkerEnricher(
				new GoodsPresaleConfigGoodsIdResolver(
						goodsPresaleConfigRepository, itemsRepository, supplierItemsRepository));
	}

	@Test
	void nonPresaleRowGetsIsPresaleFalse() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(GOODS_ID))))
				.thenReturn(List.of());
		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row).containsEntry("is_presale", false).doesNotContainKeys("presale_type", "presale_status");
	}

	@Test
	void activeDepositConfigSetsMarkers() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(GOODS_ID);
		cfg.setPresaleType("deposit");
		cfg.setDepositStart(now - 3600);
		cfg.setDepositEnd(now + 3600);
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(GOODS_ID))))
				.thenReturn(List.of(cfg));
		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_status", "in_progress");
	}

	@Test
	void goodsIdZeroFallsBackToItemId() {
		long itemId = 6001L;
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(itemId);
		cfg.setPresaleType("full");
		int now = (int) (System.currentTimeMillis() / 1000L);
		cfg.setFullStart(now - 60);
		cfg.setFullEnd(now + 3600);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", "0");
		row.put("item_id", itemId);

		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(itemId))))
				.thenReturn(List.of(cfg));

		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row).containsEntry("is_presale", true).containsEntry("presale_type", "full");
	}

	@Test
	void supplierRowUsesPlatformGoodsFromMainItemId() {
		long platformGoodsId = 9001L;
		long mainItemId = 8001L;
		long supplierGoodsId = 7001L;
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(platformGoodsId);
		cfg.setPresaleType("full");
		int now = (int) (System.currentTimeMillis() / 1000L);
		cfg.setFullStart(now - 60);
		cfg.setFullEnd(now + 3600);

		Items platform = new Items();
		platform.setItemId(mainItemId);
		platform.setGoodsId(platformGoodsId);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", String.valueOf(supplierGoodsId));
		row.put("item_id", String.valueOf(supplierGoodsId + 1));
		row.put("main_item_id", String.valueOf(mainItemId));

		when(itemsRepository.listByCompanyAndItemIds(eq(COMPANY_ID), eq(List.of(mainItemId)))).thenReturn(List.of(platform));
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(
						eq(COMPANY_ID), eq(Set.of(supplierGoodsId, supplierGoodsId + 1, platformGoodsId))))
				.thenReturn(List.of(cfg));

		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "full")
				.containsEntry("goods_id", String.valueOf(supplierGoodsId));
	}

	@Test
	void platformSupplierItemRowResolvesPresaleViaSupplierItemId() {
		long platformItemId = 6930L;
		long supplierSkuId = 282L;
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(supplierSkuId);
		cfg.setPresaleType("full");
		int now = (int) (System.currentTimeMillis() / 1000L);
		cfg.setFullStart(now - 60);
		cfg.setFullEnd(now + 3600);

		SupplierItems supplierSku = new SupplierItems();
		supplierSku.setItemId(supplierSkuId);
		supplierSku.setGoodsId(supplierSkuId);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", platformItemId);
		row.put("goods_id", platformItemId);
		row.put("default_item_id", platformItemId);
		row.put("supplier_item_id", supplierSkuId);

		when(supplierItemsRepository.listByCompanyAndItemIds(eq(COMPANY_ID), eq(List.of(supplierSkuId))))
				.thenReturn(List.of(supplierSku));
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(
						eq(COMPANY_ID),
						argThat(ids -> ids.contains(platformItemId) && ids.contains(supplierSkuId))))
				.thenReturn(List.of(cfg));

		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row).containsEntry("is_presale", true).containsEntry("presale_type", "full");
	}

	@Test
	void supplierPresaleOnSupplierGoodsIdNotOverriddenByMainItemPlatformMiss() {
		long supplierGoodsId = 7101L;
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(supplierGoodsId);
		cfg.setPresaleType("deposit");
		int now = (int) (System.currentTimeMillis() / 1000L);
		cfg.setDepositStart(now - 60);
		cfg.setDepositEnd(now + 3600);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", String.valueOf(supplierGoodsId));
		row.put("main_item_id", "0");

		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(supplierGoodsId))))
				.thenReturn(List.of(cfg));

		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row).containsEntry("is_presale", true).containsEntry("presale_type", "deposit");
	}
}