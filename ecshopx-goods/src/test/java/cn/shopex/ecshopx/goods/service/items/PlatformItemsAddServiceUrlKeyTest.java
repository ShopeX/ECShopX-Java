package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryService;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.dispatch.ItemAddEventDispatchPublisher;
import cn.shopex.ecshopx.goods.dispatch.ItemCreateEventDispatchPublisher;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository.ExtPatch;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsBarcodeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelPointAccessRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.merchant.service.MerchantQueryService;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import cn.shopex.ecshopx.promotions.service.ItemCreatePromotionGuardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlatformItemsAddServiceUrlKeyTest {

	private static final long COMPANY_ID = 1L;

	@Mock private IntroHtmlDataImageUploadService introHtmlDataImageUploadService;
	@Mock private PointMemberRuleReadService pointMemberRuleReadService;
	@Mock private MerchantQueryService merchantQueryService;
	@Mock private DistributorListQueryService distributorListQueryService;
	@Mock private ItemsMedicineService itemsMedicineService;
	@Mock private ItemProcessUpdateItemService itemProcessUpdateItemService;
	@Mock private ItemSpecParamsResolver itemSpecParamsResolver;
	@Mock private NormalItemTypeHandler normalItemTypeHandler;
	@Mock private ServicesItemTypeHandler servicesItemTypeHandler;
	@Mock private ItemsRepository itemsRepository;
	@Mock private ItemsBarcodeRepository itemsBarcodeRepository;
	@Mock private ItemStoreService itemStoreService;
	@Mock private ItemRelAttributesRepository itemRelAttributesRepository;
	@Mock private ItemsRelPointAccessRepository itemsRelPointAccessRepository;
	@Mock private ItemCreatePromotionGuardService itemCreatePromotionGuardService;
	@Mock private ItemsRelCatsWriteService itemsRelCatsWriteService;
	@Mock private ItemAddEventDispatchPublisher itemAddEventDispatchPublisher;
	@Mock private ItemCreateEventDispatchPublisher itemCreateEventDispatchPublisher;
	@Mock private ItemsMultiLangWriteService itemsMultiLangWriteService;
	@Mock private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;
	@Mock private GoodsExtConfigRepository goodsExtConfigRepository;
	@Mock private ItemsRelTagsRepository itemsRelTagsRepository;

	private PlatformItemsAddService sut;

	@BeforeEach
	void setUp() {
		ObjectMapper om = new ObjectMapper();
		GoodsExtConfigService goodsExtConfigService =
				new GoodsExtConfigService(goodsExtConfigRepository, om);
		sut =
				new PlatformItemsAddService(
						introHtmlDataImageUploadService,
						pointMemberRuleReadService,
						merchantQueryService,
						distributorListQueryService,
						itemsMedicineService,
						itemProcessUpdateItemService,
						itemSpecParamsResolver,
						normalItemTypeHandler,
						servicesItemTypeHandler,
						itemsRepository,
						itemsBarcodeRepository,
						itemStoreService,
						itemRelAttributesRepository,
						itemsRelPointAccessRepository,
						itemCreatePromotionGuardService,
						itemsRelCatsWriteService,
						itemAddEventDispatchPublisher,
						itemCreateEventDispatchPublisher,
						itemsMultiLangWriteService,
						om,
						goodsSearchIndexDirtyFanout,
						goodsExtConfigService,
						itemsRelTagsRepository);

		lenient().when(itemsMultiLangWriteService.resolveLang(any())).thenReturn("zh-CN");
		lenient().when(pointMemberRuleReadService.getPointRule(anyLong())).thenReturn(Map.of("access", "order"));
		lenient()
				.doAnswer(
						inv -> {
							Map<String, Object> work = inv.getArgument(0);
							Map<String, Object> src = inv.getArgument(1);
							work.put("approve_status", "onsale");
							work.put("price", src.get("price") != null ? Integer.parseInt(src.get("price").toString()) : 1000);
							work.put("item_bn", src.getOrDefault("item_bn", "BN1").toString());
							work.put("goods_bn", "GBN1");
							work.put("barcode", "");
							work.put("weight", 0.0);
							return null;
						})
				.when(itemSpecParamsResolver)
				.resolve(any(), any(), any());
		lenient()
				.when(normalItemTypeHandler.createRelItem(any(), any(), any()))
				.thenAnswer(inv -> inv.getArgument(0));
		lenient().doNothing().when(itemsRepository).updateByItemId(anyLong(), anyLong(), any());
		lenient().doNothing().when(itemsRepository).updateByItemIds(anyLong(), any(), anyLong(), anyLong());
		lenient().doNothing().when(itemsRepository).clearDefaultFlagExcept(anyLong(), anyLong(), anyLong());
		lenient().doNothing().when(itemsRepository).setDefaultItem(anyLong(), anyLong(), anyBoolean());
		lenient().doNothing().when(itemsBarcodeRepository).saveBarcode(anyLong(), anyLong(), anyLong(), anyLong(), any());
		lenient().doNothing().when(itemStoreService).overwriteItemStore(anyLong(), anyInt(), anyLong());
	}

	@Test
	void addItemsTransactional_multiSpecCreate_savesExtConfigByStableGoodsId() {
		AtomicLong seq = new AtomicLong(200L);
		doAnswer(
						inv -> {
							Items row = inv.getArgument(0);
							row.setItemId(seq.incrementAndGet());
							return null;
						})
				.when(itemsRepository)
				.insert(any(Items.class));
		when(goodsExtConfigRepository.existsUrlKeyExcludingGoods(COMPANY_ID, "openmove", 0L))
				.thenReturn(false);
		when(goodsExtConfigRepository.existsUrlKeyExcludingGoods(COMPANY_ID, "openmove", 201L))
				.thenReturn(false);

		Map<String, Object> params = baseMultiSpecParams();
		params.put("url_key", "openmove");
		params.put("item_descriptions", List.of(Map.of("pic", "https://img/d1.jpg", "desc", "轻量机身")));
		params.put("share_pic", "https://img/share.jpg");
		params.put("share_title", "OpenMove 运动耳机");
		params.put("share_desc", "开放双耳，舒适安全");

		long defaultItemId = sut.addItemsTransactional(params);

		assertEquals(202L, defaultItemId);
		ArgumentCaptor<ExtPatch> patchCaptor = ArgumentCaptor.forClass(ExtPatch.class);
		// SPU goods_id is anchored to first created SKU (201L), even when lowest-price default SKU is 202L
		verify(goodsExtConfigRepository).upsertPatch(eq(COMPANY_ID), eq(201L), patchCaptor.capture());
		ExtPatch patch = patchCaptor.getValue();
		assertTrue(patch.touchUrlKey());
		assertEquals("openmove", patch.urlKey());
		assertTrue(patch.touchItemDescriptions());
		assertEquals("https://img/share.jpg", patch.sharePic());
		assertEquals("OpenMove 运动耳机", patch.shareTitle());
		assertEquals("开放双耳，舒适安全", patch.shareDesc());
	}

	@Test
	void addItemsTransactional_duplicateUrlKey_throwsResourceExceptionBeforeInsert() {
		when(goodsExtConfigRepository.existsUrlKeyExcludingGoods(COMPANY_ID, "openmove", 0L))
				.thenReturn(true);

		Map<String, Object> params = baseMultiSpecParams();
		params.put("url_key", "openmove");

		assertThrows(ResourceException.class, () -> sut.addItemsTransactional(params));
		verify(itemsRepository, never()).insert(any(Items.class));
	}

	@Test
	void addItemsTransactional_updateExplicitEmptyString_clearsFieldsToNullInGoodsExtConfig() {
		Items existing = new Items();
		existing.setItemId(101L);
		existing.setDefaultItemId(101L);
		existing.setGoodsId(101L);
		when(itemsRepository.getByItemIdAndCompany(101L, COMPANY_ID)).thenReturn(existing);

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("company_id", COMPANY_ID);
		params.put("item_type", "normal");
		params.put("nospec", "true");
		params.put("item_id", 101L);
		params.put("item_name", "OpenMove");
		params.put("price", 9900);
		params.put("url_key", "   ");
		params.put("item_descriptions", List.of());
		params.put("share_title", "");
		params.put("isCreateRelData", Boolean.FALSE);

		sut.addItemsTransactional(params);

		ArgumentCaptor<ExtPatch> patchCaptor = ArgumentCaptor.forClass(ExtPatch.class);
		verify(goodsExtConfigRepository).upsertPatch(eq(COMPANY_ID), eq(101L), patchCaptor.capture());
		ExtPatch patch = patchCaptor.getValue();
		assertTrue(patch.touchUrlKey());
		assertEquals(null, patch.urlKey());
		assertTrue(patch.touchItemDescriptions());
		assertEquals(null, patch.itemDescriptionsJson());
		assertTrue(patch.touchShareTitle());
		assertEquals(null, patch.shareTitle());
		assertFalse(patch.touchSharePic());
	}

	@Test
	void addItemsTransactional_updateWithoutExtKeys_doesNotTouchGoodsExtConfigEvenWhenDefaultSkuChanges() {
		Items oldDefault = new Items();
		oldDefault.setItemId(101L);
		oldDefault.setDefaultItemId(101L);
		oldDefault.setGoodsId(101L);
		Items sibling = new Items();
		sibling.setItemId(102L);
		sibling.setDefaultItemId(101L);
		sibling.setGoodsId(101L);
		when(itemsRepository.getByItemIdAndCompany(101L, COMPANY_ID)).thenReturn(oldDefault);

		Map<String, Object> params = baseMultiSpecParams();
		params.put("item_id", 101L);
		params.put(
				"spec_items",
				List.of(
						Map.of("item_id", 101L, "price", 20000, "item_bn", "SKU-1"),
						Map.of("item_id", 102L, "price", 9900, "item_bn", "SKU-2")));

		long newDefaultId = sut.addItemsTransactional(params);

		assertEquals(102L, newDefaultId);
		verify(goodsExtConfigRepository, never()).upsertPatch(anyLong(), anyLong(), any());
		verify(itemsRelTagsRepository).migrateItemId(COMPANY_ID, 101L, 102L);
	}

	private static Map<String, Object> baseMultiSpecParams() {
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("company_id", COMPANY_ID);
		params.put("item_type", "normal");
		params.put("nospec", "false");
		params.put("item_name", "OpenMove");
		params.put("isCreateRelData", Boolean.FALSE);
		params.put(
				"spec_items",
				List.of(
						Map.of("price", 20000, "item_bn", "SKU-1"),
						Map.of("price", 9900, "item_bn", "SKU-2")));
		return params;
	}
}
