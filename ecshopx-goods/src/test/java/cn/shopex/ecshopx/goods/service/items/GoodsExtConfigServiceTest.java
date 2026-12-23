package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsExtConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository.ExtPatch;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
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
class GoodsExtConfigServiceTest {

	@Mock private GoodsExtConfigRepository repository;

	private GoodsExtConfigService sut;

	@BeforeEach
	void setUp() {
		sut = new GoodsExtConfigService(repository, new ObjectMapper());
	}

	@Test
	void preparePatchOrThrow_absentAllKeysOrNonSelfGoods_returnsNull() {
		assertNull(sut.preparePatchOrThrow(Map.of("item_name", "OpenMove")));
		assertNull(
				sut.preparePatchOrThrow(
						Map.of("distributor_id", 12, "url_key", "openmove", "share_title", "x")));
		assertNull(
				sut.preparePatchOrThrow(
						Map.of("supplier_id", 3, "url_key", "openmove", "share_title", "x")));
	}

	@Test
	void preparePatchOrThrow_validatesItemDescriptionsAndShareFields() {
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("url_key", "openmove");
		params.put(
				"item_descriptions",
				List.of(
						Map.of("pic", " https://cdn/1.png ", "desc", " 防水 "),
						Map.of("pic", "", "desc", "轻量")));
		params.put("share_pic", " https://cdn/share.jpg ");
		params.put("share_title", " 韶音 OpenMove ");
		params.put("share_desc", " 骨传导运动耳机 ");

		ExtPatch patch = sut.preparePatchOrThrow(params);
		assertNotNull(patch);
		assertTrue(patch.touchUrlKey());
		assertEquals("openmove", patch.urlKey());
		assertTrue(patch.touchItemDescriptions());
		assertEquals(
				"[{\"pic\":\"https://cdn/1.png\",\"desc\":\"防水\"},{\"pic\":\"\",\"desc\":\"轻量\"}]",
				patch.itemDescriptionsJson());
		assertEquals("https://cdn/share.jpg", patch.sharePic());
		assertEquals("韶音 OpenMove", patch.shareTitle());
		assertEquals("骨传导运动耳机", patch.shareDesc());
	}

	@Test
	void preparePatchOrThrow_rejectsInvalidItemDescriptionsAndOverlongShareFields() {
		// 空行（pic 与 desc 同时为空）
		assertThrows(
				ResourceException.class,
				() ->
						sut.preparePatchOrThrow(
								Map.of("item_descriptions", List.of(Map.of("pic", " ", "desc", "")))));

		// 超过 20 条
		List<Map<String, String>> tooMany = new ArrayList<>();
		for (int i = 0; i < 21; i++) {
			tooMany.add(Map.of("pic", "", "desc", "d" + i));
		}
		assertThrows(
				ResourceException.class, () -> sut.preparePatchOrThrow(Map.of("item_descriptions", tooMany)));

		// 分享标题超 255 字符
		assertThrows(
				ResourceException.class,
				() -> sut.preparePatchOrThrow(Map.of("share_title", "a".repeat(256))));
		assertThrows(
				ResourceException.class,
				() -> sut.preparePatchOrThrow(Map.of("share_pic", "a".repeat(501))));
		assertThrows(
				ResourceException.class,
				() -> sut.preparePatchOrThrow(Map.of("share_desc", "a".repeat(501))));
	}

	@Test
	void enrichDetail_populatesDefaultsWhenMissingAndFullFieldsWhenConfigured() {
		Map<String, Object> emptyDetail = new LinkedHashMap<>();
		when(repository.findByCompanyAndGoodsId(1L, 101L)).thenReturn(null);
		sut.enrichDetail(1L, 101L, emptyDetail);
		assertFalse(emptyDetail.containsKey("url_key"));
		assertEquals(List.of(), emptyDetail.get("item_descriptions"));
		assertEquals("", emptyDetail.get("share_pic"));
		assertEquals("", emptyDetail.get("share_title"));
		assertEquals("", emptyDetail.get("share_desc"));

		GoodsExtConfig ext = new GoodsExtConfig();
		ext.setGoodsId(101L);
		ext.setUrlKey("openmove");
		ext.setItemDescriptions("[{\"pic\":\"https://cdn/1.png\",\"desc\":\"防水\"}]");
		ext.setSharePic("https://cdn/share.png");
		ext.setShareTitle("分享标题");
		ext.setShareDesc("分享描述");
		when(repository.findByCompanyAndGoodsId(1L, 101L)).thenReturn(ext);

		Map<String, Object> richDetail = new LinkedHashMap<>();
		sut.enrichDetail(1L, 101L, richDetail);
		assertEquals("openmove", richDetail.get("url_key"));
		assertEquals(
				List.of(Map.of("pic", "https://cdn/1.png", "desc", "防水")),
				richDetail.get("item_descriptions"));
		assertEquals("https://cdn/share.png", richDetail.get("share_pic"));
		assertEquals("分享标题", richDetail.get("share_title"));
		assertEquals("分享描述", richDetail.get("share_desc"));
	}

	@Test
	void enrichListUrlKeysAndSharePayload_followOmitEmptyUrlKeyContract() {
		when(repository.mapUrlKeyByCompanyAndGoodsIds(1L, Set.of(101L, 102L)))
				.thenReturn(Map.of(101L, "openmove"));

		Map<String, Object> r1 = new LinkedHashMap<>(Map.of("item_id", 1001L, "goods_id", 101L));
		Map<String, Object> r2 = new LinkedHashMap<>(Map.of("item_id", 1002L, "goods_id", 102L));
		sut.enrichListUrlKeys(1L, List.of(r1, r2));
		assertEquals("openmove", r1.get("url_key"));
		assertFalse(r2.containsKey("url_key"));

		Items shareItem = new Items();
		shareItem.setItemId(1001L);
		shareItem.setGoodsId(101L);
		GoodsExtConfig ext = new GoodsExtConfig();
		ext.setUrlKey("openmove");
		ext.setSharePic("https://cdn/s.jpg");
		ext.setShareTitle("T");
		ext.setShareDesc("D");
		when(repository.findByCompanyAndGoodsId(1L, 101L)).thenReturn(ext);

		Map<String, Object> shareOut = new LinkedHashMap<>();
		sut.enrichSharePayload(1L, shareItem, shareOut);
		assertEquals("openmove", shareOut.get("url_key"));
		assertEquals("https://cdn/s.jpg", shareOut.get("share_pic"));
		assertEquals("T", shareOut.get("share_title"));
		assertEquals("D", shareOut.get("share_desc"));
	}
}
