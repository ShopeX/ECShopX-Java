package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsBarcodeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.SearchIndexSyncScheduler;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleSupplierPlatformSyncService;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import cn.shopex.ecshopx.supplier.service.SupplierItemsAttrPersistenceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierItemsReviewGoodsServiceShopBarcodeDualWriteTest {

	@Mock
	private SupplierItemsRepository supplierItemsRepository;

	@Mock
	private ItemsRepository itemsRepository;

	@Mock
	private ItemStoreService itemStoreService;

	@Mock
	private ItemRelAttributesRepository itemRelAttributesRepository;

	@Mock
	private ItemsRelCatsRepository itemsRelCatsRepository;

	@Mock
	private ItemsBarcodeRepository itemsBarcodeRepository;

	@Mock
	private SupplierItemsAttrPersistenceService supplierItemsAttrPersistenceService;

	@Mock
	private ObjectMapper objectMapper;

	@Mock
	private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	@Mock
	private SearchIndexSyncScheduler searchIndexSyncScheduler;

	@Mock
	private GoodsPresaleSupplierPlatformSyncService goodsPresaleSupplierPlatformSyncService;

	@InjectMocks
	private SupplierItemsReviewGoodsService sut;

	@Test
	void syncToShop_dualWritesItemsBarcodeWithDistributorId() {
		when(itemsCategoryDistributorIdResolver.resolveProductModel(7001L)).thenReturn("platform");

		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(100L);
		supplier.setSupplierId(9);
		supplier.setIsMarket(1);
		supplier.setAuditStatus("approved");
		supplier.setDefaultItemId(42L);
		supplier.setItemId(42L);
		supplier.setBarcode("690088");
		supplier.setIsDefault(true);

		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(7001L, 100L)).thenReturn(List.of(supplier));
		when(itemsRepository.getBySupplierItemIdCompanyAndDistributor(100L, 7001L, 88L)).thenReturn(null);
		when(itemsRepository.getBySupplierItemIdCompanyAndDistributor(42L, 7001L, 88L)).thenReturn(null);
		when(supplierItemsAttrPersistenceService.listByCompanyIdAndItemIdAndAttributeType(anyLong(), anyLong(), any()))
				.thenReturn(List.of());
		doAnswer(invocation -> {
			Items row = invocation.getArgument(0);
			row.setItemId(9101L);
			return null;
		}).when(itemsRepository).insert(any());

		sut.syncToShop(7001L, 88L, 42L);

		org.mockito.ArgumentCaptor<Items> created = org.mockito.ArgumentCaptor.forClass(Items.class);
		verify(itemsRepository).insert(created.capture());
		// ECX-11778：首次同步店铺副本销售价取供应商价、初始库存为 0
		org.assertj.core.api.Assertions.assertThat(created.getValue().getDistributorId()).isEqualTo(88);
		verify(itemStoreService).adjustBookStock(7001L, 9101L, 0, 88L);
		verify(itemsBarcodeRepository).saveBarcode(eq(7001L), eq(88L), eq(9101L), eq(9101L), eq("690088"));
	}

	@Test
	void syncToShop_existingItem_preservesSalePriceAndInventory() {
		when(itemsCategoryDistributorIdResolver.resolveProductModel(7001L)).thenReturn("platform");

		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(100L);
		supplier.setSupplierId(9);
		supplier.setIsMarket(1);
		supplier.setAuditStatus("approved");
		supplier.setDefaultItemId(42L);
		supplier.setItemId(42L);
		supplier.setIsDefault(true);
		supplier.setItemName("编辑后标题");
		supplier.setPrice(1200);
		supplier.setCostPrice(800);
		supplier.setMarketPrice(1500);
		supplier.setStore(99);
		supplier.setPresaleStock(33);

		Items existing = new Items();
		existing.setItemId(9102L);
		existing.setGoodsId(9102L);
		existing.setSupplierItemId(42);
		existing.setDistributorId(88);
		existing.setPrice(2400);
		existing.setStore(7);

		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(7001L, 100L)).thenReturn(List.of(supplier));
		when(itemsRepository.getBySupplierItemIdCompanyAndDistributor(100L, 7001L, 88L)).thenReturn(existing);
		when(itemsRepository.getBySupplierItemIdCompanyAndDistributor(42L, 7001L, 88L)).thenReturn(existing);
		when(itemsRepository.listByGoodsIds(List.of(9102L))).thenReturn(List.of(existing));

		sut.syncToShop(7001L, 88L, 42L);

		org.mockito.ArgumentCaptor<Items> patch = org.mockito.ArgumentCaptor.forClass(Items.class);
		verify(itemsRepository).updateByItemId(eq(9102L), eq(7001L), patch.capture());
		// ECX-11778：再次同步不覆盖店铺销售价与库存
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getItemName()).isEqualTo("编辑后标题");
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getPrice()).isNull();
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getCostPrice()).isEqualTo(800);
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getMarketPrice()).isEqualTo(1500);
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getStore()).isNull();
		verify(itemStoreService, never()).adjustBookStock(anyLong(), anyLong(), anyInt(), anyLong());
		verify(itemsRepository, never()).insert(any());
	}
}
