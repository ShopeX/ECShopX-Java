package cn.shopex.ecshopx.goods.service.detailad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAd;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAdRelGoods;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdRelGoodsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsDetailAdFrontServiceTest {

	@Mock private GoodsDetailAdMapper adMapper;
	@Mock private GoodsDetailAdRelGoodsMapper relGoodsMapper;

	private GoodsDetailAdFrontService service;

	@BeforeAll
	static void initMybatisMeta() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, GoodsDetailAd.class);
		TableInfoHelper.initTableInfo(assistant, GoodsDetailAdRelGoods.class);
	}

	@BeforeEach
	void setUp() {
		service = new GoodsDetailAdFrontService(adMapper, relGoodsMapper);
	}

	@Test
	void listForDetail_returnsMultipleAllAndSpecifiedAds() {
		// 全部商品广告 1001 + 指定当前SPU全规格 1002 + 指定给其他SPU的 1003
		when(adMapper.selectList(any()))
				.thenReturn(
						List.of(
								ad(1001L, GoodsDetailAdAdminService.SCOPE_ALL, 3),
								ad(1002L, GoodsDetailAdAdminService.SCOPE_SPECIFIED, 2),
								ad(1003L, GoodsDetailAdAdminService.SCOPE_SPECIFIED, 1)));
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1002L, 50L, 0L)));

		List<Map<String, Object>> out = service.listForDetail(1L, 50L, 501L);

		assertEquals(List.of(1001L, 1002L), out.stream().map(r -> r.get("id")).toList());
	}

	@Test
	void listForDetail_specifiedSkuMatchesOnlyThatSku() {
		when(adMapper.selectList(any()))
				.thenReturn(List.of(ad(1002L, GoodsDetailAdAdminService.SCOPE_SPECIFIED, 2)));
		// 当前 SKU=501，关联行只给 SKU=502 时 mapper 查询条件已排除，mock 返回空
		when(relGoodsMapper.selectList(any())).thenReturn(List.of());

		List<Map<String, Object>> out = service.listForDetail(1L, 50L, 501L);

		assertTrue(out.isEmpty());
	}

	@Test
	void listForDetail_noGoodsIdReturnsEmpty() {
		assertTrue(service.listForDetail(1L, null, 501L).isEmpty());
		assertTrue(service.listForDetail(1L, 0L, 501L).isEmpty());
	}

	private static GoodsDetailAd ad(long id, int scope, int sort) {
		GoodsDetailAd ad = new GoodsDetailAd();
		ad.setId(id);
		ad.setCompanyId(1L);
		ad.setName("ad-" + id);
		ad.setPosition(GoodsDetailAdAdminService.POSITION_NAVERPAY_TOP);
		ad.setImageUrl("https://cdn.example.com/" + id + ".jpg");
		ad.setGoodsScope(scope);
		ad.setSort(sort);
		ad.setStatus(GoodsDetailAdAdminService.STATUS_PUBLISHED);
		return ad;
	}

	private static GoodsDetailAdRelGoods rel(long adId, long goodsId, long itemId) {
		GoodsDetailAdRelGoods rel = new GoodsDetailAdRelGoods();
		rel.setCompanyId(1L);
		rel.setAdId(adId);
		rel.setGoodsId(goodsId);
		rel.setItemId(itemId);
		return rel;
	}
}
