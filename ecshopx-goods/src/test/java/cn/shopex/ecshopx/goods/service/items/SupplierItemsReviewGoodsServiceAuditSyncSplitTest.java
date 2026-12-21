package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.domain.SupplierItemsAuditPatch;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import cn.shopex.ecshopx.supplier.service.SupplierItemsAttrPersistenceService;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsBarcodeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.SearchIndexSyncScheduler;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleSupplierPlatformSyncService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class SupplierItemsReviewGoodsServiceAuditSyncSplitTest {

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
	void reviewGoods_approved_onlyUpdatesAuditStatus() {
		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(100L);
		supplier.setSupplierId(9);
		supplier.setIsMarket(1);
		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);

		Map<String, Object> params = new HashMap<>();
		params.put("company_id", 7001L);
		params.put("audit_status", "approved");
		params.put("audit_reason", "ok");

		sut.reviewGoods(params, 42L);

		verify(supplierItemsRepository).updateAuditByGoodsId(eq(7001L), eq(100L), any(SupplierItemsAuditPatch.class));
		verify(itemsRepository, never()).insert(any());
		verify(itemsRepository, never()).updateByItemId(anyLong(), anyLong(), any());
		verify(itemsRepository, never()).updateApproveStatusByCompanyAndGoodsId(anyLong(), anyLong(), any());
		verify(itemsRepository, never()).updateAuditByCompanyAndItemIds(anyLong(), any(), any(), any(), anyInt());
	}

	@Test
	void reviewGoods_rejected_resetsSyncedPoolAuditLikeSupplierEdit() {
		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(100L);
		supplier.setItemId(42L);
		supplier.setSupplierId(9);
		supplier.setIsMarket(1);
		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);
		lenient().when(supplierItemsRepository.listByCompanyIdAndGoodsId(7001L, 100L)).thenReturn(java.util.List.of(supplier));

		Items platform = new Items();
		platform.setItemId(2735L);
		platform.setGoodsId(2735L);
		platform.setSupplierItemId(42);
		platform.setDistributorId(0);
		platform.setApproveStatus("onsale");
		Items shop = new Items();
		shop.setItemId(2737L);
		shop.setGoodsId(2737L);
		shop.setSupplierItemId(42);
		shop.setDistributorId(3046);
		shop.setApproveStatus("onsale");
		lenient().when(itemsRepository.listByCompanyIdAndSupplierItemIds(eq(7001L), any()))
				.thenReturn(java.util.List.of(platform, shop));

		Map<String, Object> params = new HashMap<>();
		params.put("company_id", 7001L);
		params.put("audit_status", "rejected");
		params.put("audit_reason", "123");

		sut.reviewGoods(params, 42L);

		verify(supplierItemsRepository).updateAuditByGoodsId(eq(7001L), eq(100L), any(SupplierItemsAuditPatch.class));
		verify(itemsRepository).updateAuditByCompanyAndItemIds(
				eq(7001L), eq(java.util.List.of(2735L, 2737L)), eq("rejected"), eq("123"), anyInt());
		verify(itemsRepository, never()).updateApproveStatusByCompanyAndGoodsId(anyLong(), anyLong(), any());
	}

	@Test
	void syncToPool_approved_delegatesToPoolSync() {
		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(100L);
		supplier.setSupplierId(9);
		supplier.setIsMarket(1);
		supplier.setAuditStatus("approved");
		supplier.setDefaultItemId(42L);
		supplier.setItemId(42L);
		supplier.setBarcode("690001");
		supplier.setPrice(1200);
		supplier.setStore(99);
		supplier.setIsDefault(true);
		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(7001L, 100L)).thenReturn(java.util.List.of(supplier));
		when(itemsRepository.getBySupplierItemIdAndCompany(100L, 7001L)).thenReturn(null);
		when(itemsRepository.getBySupplierItemIdAndCompany(42L, 7001L)).thenReturn(null);
		when(supplierItemsAttrPersistenceService.listByCompanyIdAndItemIdAndAttributeType(anyLong(), anyLong(), any()))
				.thenReturn(java.util.List.of());
		doAnswer(invocation -> {
			Items row = invocation.getArgument(0);
			row.setItemId(9001L);
			return null;
		}).when(itemsRepository).insert(any());

		sut.syncToPool(7001L, 42L);

		org.mockito.ArgumentCaptor<Items> created = org.mockito.ArgumentCaptor.forClass(Items.class);
		verify(itemsRepository).insert(created.capture());
		org.assertj.core.api.Assertions.assertThat(created.getValue().getPrice()).isEqualTo(1200);
		// ECX-11778：首次同步库存为 0，不取供应商库存
		org.assertj.core.api.Assertions.assertThat(created.getValue().getStore()).isZero();
		verify(itemStoreService).adjustBookStock(7001L, 9001L, 0, 0L);
		verify(itemsBarcodeRepository).saveBarcode(eq(7001L), eq(0L), eq(9001L), eq(9001L), eq("690001"));
	}
	@org.junit.jupiter.params.ParameterizedTest
	@org.junit.jupiter.params.provider.ValueSource(ints = {0, 99})
	void syncToPool_existingItem_preservesSalePriceAndInventory(int supplierStore) {		SupplierItems supplier = new SupplierItems();
		supplier.setCompanyId(7001L);
		supplier.setGoodsId(42L);
		supplier.setItemId(42L);
		supplier.setDefaultItemId(42L);
		supplier.setIsDefault(true);
		supplier.setAuditStatus("approved");
		supplier.setItemName("更新后的标题");
		supplier.setPrice(1200);
		supplier.setCostPrice(800);
		supplier.setMarketPrice(1500);
		supplier.setStore(supplierStore);
		supplier.setPresaleStock(33);
		Items existing = new Items();
		existing.setItemId(9001L);
		existing.setGoodsId(9001L);
		existing.setPrice(2400);
		existing.setStore(7);
		when(supplierItemsRepository.findByItemId(42L)).thenReturn(supplier);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(7001L, 42L)).thenReturn(java.util.List.of(supplier));
		when(itemsRepository.getBySupplierItemIdAndCompany(42L, 7001L)).thenReturn(existing);

		sut.syncToPool(7001L, 42L);

		org.mockito.ArgumentCaptor<Items> patch = org.mockito.ArgumentCaptor.forClass(Items.class);
		verify(itemsRepository).updateByItemId(eq(9001L), eq(7001L), patch.capture());
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getItemName()).isEqualTo("更新后的标题");
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getPrice()).isNull();
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getCostPrice()).isEqualTo(800);
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getMarketPrice()).isEqualTo(1500);
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getStore()).isNull();
		org.assertj.core.api.Assertions.assertThat(patch.getValue().getPresaleStock()).isEqualTo(33);
		verify(itemStoreService, never()).adjustBookStock(anyLong(), anyLong(), anyInt(), anyLong());
	}

}
