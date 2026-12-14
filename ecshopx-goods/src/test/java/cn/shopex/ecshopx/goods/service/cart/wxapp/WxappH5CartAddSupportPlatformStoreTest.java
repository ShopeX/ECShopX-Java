package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsMedicineRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.distributor.DistributorItemSkuInfoForStoreService;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.ItemSpecImageLookupService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.presale.PresaleSkuStockResolver;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailPromotionActivityService;
import cn.shopex.ecshopx.promotions.service.CartMemberpreferenceValidationService;
import cn.shopex.ecshopx.promotions.service.GoodsItemsListPromotionEnrichmentService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappH5CartAddSupportPlatformStoreTest {

	private static final long COMPANY = 88L;
	private static final long SHOP = 50L;
	private static final long ITEM = 1001L;

	@Mock ItemsRepository itemsRepository;
	@Mock ItemsMedicineRepository itemsMedicineRepository;
	@Mock DistributorMapper distributorMapper;
	@Mock DistributorItemSkuInfoForStoreService distributorItemSkuInfoForStoreService;
	@Mock WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService;
	@Mock GoodsItemsListPromotionEnrichmentService goodsItemsListPromotionEnrichmentService;
	@Mock WxappH5PackageCartSupport wxappH5PackageCartSupport;
	@Mock PointsmallCartSkuLoadService pointsmallCartSkuLoadService;
	@Mock CartMemberpreferenceValidationService cartMemberpreferenceValidationService;
	@Mock ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;
	@Mock WxappH5DistributorCartPromotionService wxappH5DistributorCartPromotionService;
	@Mock ItemSpecImageLookupService itemSpecImageLookupService;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock GoodsPresaleStatusPort goodsPresaleStatusPort;
	@Mock PresaleSkuStockResolver presaleSkuStockResolver;

	private WxappH5CartAddSupport support;

	@BeforeEach
	void setUp() {
		support = new WxappH5CartAddSupport(
				itemsRepository,
				itemsMedicineRepository,
				distributorMapper,
				distributorItemSkuInfoForStoreService,
				wxappGoodsItemsDetailPromotionActivityService,
				goodsItemsListPromotionEnrichmentService,
				wxappH5PackageCartSupport,
				pointsmallCartSkuLoadService,
				cartMemberpreferenceValidationService,
				itemLogisticsStoreEnricher,
				wxappH5DistributorCartPromotionService,
				itemSpecImageLookupService,
				onlineRuleInventoryService,
				itemsCategoryDistributorIdResolver,
				goodsPresaleStatusPort,
				presaleSkuStockResolver);
	}

	@Test
	void addCart_platform_ignoresDistributorItemsStore_usesItemsStore() {
		when(itemsCategoryDistributorIdResolver.isBbcPlatformMenuType(COMPANY)).thenReturn(true);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);

		Items base = new Items();
		base.setItemName("sku");
		base.setPics("pic.jpg");
		base.setPrice(1000);
		base.setStore(100);
		base.setApproveStatus("onsale");
		when(itemsRepository.getByItemIdAndCompany(ITEM, COMPANY)).thenReturn(base);
		when(itemSpecImageLookupService.resolveDisplayPic(eq(COMPANY), eq(ITEM), any())).thenReturn("pic.jpg");

		DistributorItems di = new DistributorItems();
		di.setIsTotalStore(false);
		di.setStore(2L);
		di.setPrice(9900L);
		di.setIsCanSale(true);
		when(distributorItemSkuInfoForStoreService.findRow(COMPANY, ITEM, SHOP)).thenReturn(di);
		when(itemLogisticsStoreEnricher.combineEffectiveStore(eq(COMPANY), eq(SHOP), eq(100), eq(base)))
				.thenReturn(100);
		when(wxappGoodsItemsDetailPromotionActivityService.getCurrentActivityByItemId(
						COMPANY, ITEM, SHOP, 1L))
				.thenReturn(null);
		doNothing().when(goodsItemsListPromotionEnrichmentService).enrich(any(), anyLong());

		Map<String, Object> params = new HashMap<>();
		params.put("company_id", COMPANY);
		params.put("item_id", ITEM);
		params.put("shop_id", SHOP);
		params.put("shop_type", "distributor");
		params.put("num", 10);
		params.put("user_id", 1L);

		assertDoesNotThrow(() -> support.formatAddCartData(params, null));
	}
}