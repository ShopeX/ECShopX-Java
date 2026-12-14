package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsMedicineRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.distributor.DistributorItemSkuInfoForStoreService;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.ItemSpecImageLookupService;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.presale.PresaleSkuStockResolver;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailPromotionActivityService;
import cn.shopex.ecshopx.promotions.service.CartMemberpreferenceValidationService;
import cn.shopex.ecshopx.promotions.service.GoodsItemsListPromotionEnrichmentService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappH5CartAddSupportPresaleStockTest {

	private static final long COMPANY = 38L;
	private static final long SHOP = 129L;
	private static final long ITEM = 10625L;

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
	void addCart_activePresale_usesPresaleStock_notDistributorStore() {
		when(itemsCategoryDistributorIdResolver.isBbcPlatformMenuType(COMPANY)).thenReturn(false);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(true);

		Items base = new Items();
		base.setItemName("全款预售");
		base.setPics("pic.jpg");
		base.setPrice(300);
		base.setStore(1);
		base.setPresaleStock(2);
		base.setApproveStatus("onsale");
		base.setDistributorId((int) SHOP);
		when(itemsRepository.getByItemIdAndCompany(ITEM, COMPANY)).thenReturn(base);
		when(itemSpecImageLookupService.resolveDisplayPic(eq(COMPANY), eq(ITEM), any())).thenReturn("pic.jpg");

		when(distributorItemSkuInfoForStoreService.findRow(COMPANY, ITEM, SHOP)).thenReturn(null);
		when(itemLogisticsStoreEnricher.combineEffectiveStore(eq(COMPANY), eq(SHOP), eq(1), eq(base))).thenReturn(1);
		when(onlineRuleInventoryService.effectiveSource(COMPANY, SHOP, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		when(onlineRuleInventoryService.mergedSellable(any(), eq(COMPANY), eq(SHOP), eq(ITEM))).thenReturn(0);
		when(goodsPresaleStatusPort.activePresaleItemIds(eq(COMPANY), eq(List.of(ITEM)))).thenReturn(Set.of(ITEM));
		when(presaleSkuStockResolver.resolve(COMPANY, base)).thenReturn(2);
		when(wxappGoodsItemsDetailPromotionActivityService.getCurrentActivityByItemId(
						COMPANY, ITEM, SHOP, 1L))
				.thenReturn(null);
		doNothing().when(goodsItemsListPromotionEnrichmentService).enrich(any(), anyLong());

		Map<String, Object> params = new HashMap<>();
		params.put("company_id", COMPANY);
		params.put("item_id", ITEM);
		params.put("shop_id", SHOP);
		params.put("shop_type", "distributor");
		params.put("num", 2);
		params.put("user_id", 1L);

		assertThatCode(() -> support.formatAddCartData(params, null)).doesNotThrowAnyException();
	}

	@Test
	void addCart_activePresale_presaleStockInsufficient() {
		when(itemsCategoryDistributorIdResolver.isBbcPlatformMenuType(COMPANY)).thenReturn(false);
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);

		Items base = new Items();
		base.setItemName("全款预售");
		base.setPics("pic.jpg");
		base.setPrice(300);
		base.setStore(0);
		base.setPresaleStock(1);
		base.setApproveStatus("onsale");
		when(itemsRepository.getByItemIdAndCompany(ITEM, COMPANY)).thenReturn(base);
		when(itemSpecImageLookupService.resolveDisplayPic(eq(COMPANY), eq(ITEM), any())).thenReturn("pic.jpg");
		when(distributorItemSkuInfoForStoreService.findRow(COMPANY, ITEM, SHOP)).thenReturn(null);
		when(itemLogisticsStoreEnricher.combineEffectiveStore(eq(COMPANY), eq(SHOP), eq(0), eq(base))).thenReturn(0);
		when(goodsPresaleStatusPort.activePresaleItemIds(eq(COMPANY), eq(List.of(ITEM)))).thenReturn(Set.of(ITEM));
		when(presaleSkuStockResolver.resolve(COMPANY, base)).thenReturn(1);
		when(wxappGoodsItemsDetailPromotionActivityService.getCurrentActivityByItemId(
						COMPANY, ITEM, SHOP, 1L))
				.thenReturn(null);

		Map<String, Object> params = new HashMap<>();
		params.put("company_id", COMPANY);
		params.put("item_id", ITEM);
		params.put("shop_id", SHOP);
		params.put("shop_type", "distributor");
		params.put("num", 2);
		params.put("user_id", 1L);

		assertThatThrownBy(() -> support.formatAddCartData(params, null))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("库存不足");
	}
}