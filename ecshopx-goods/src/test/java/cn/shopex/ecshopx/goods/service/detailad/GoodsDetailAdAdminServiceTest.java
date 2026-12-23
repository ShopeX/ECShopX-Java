package cn.shopex.ecshopx.goods.service.detailad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAd;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAdRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdRelGoodsMapper;
import cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdAdminService.RelGoodsInput;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsDetailAdAdminServiceTest {

	@Mock private GoodsDetailAdMapper adMapper;
	@Mock private GoodsDetailAdRelGoodsMapper relGoodsMapper;
	@Mock private ItemsMapper itemsMapper;

	private GoodsDetailAdAdminService service;

	@BeforeAll
	static void initMybatisMeta() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, GoodsDetailAd.class);
		TableInfoHelper.initTableInfo(assistant, GoodsDetailAdRelGoods.class);
		TableInfoHelper.initTableInfo(assistant, Items.class);
	}

	@BeforeEach
	void setUp() {
		service = new GoodsDetailAdAdminService(adMapper, relGoodsMapper, itemsMapper);
	}

	@Test
	void create_allScope_allowsSamePositionWithoutGoods() {
		mockDetailAfterInsert();
		Map<String, Object> out =
				service.create(
						1L,
						"Naverpay优惠",
						GoodsDetailAdAdminService.POSITION_NAVERPAY_TOP,
						"https://cdn.example.com/ad.jpg",
						null,
						null,
						null,
						GoodsDetailAdAdminService.SCOPE_ALL,
						2,
						List.of());

		assertEquals(GoodsDetailAdAdminService.STATUS_UNPUBLISHED, out.get("status"));
		ArgumentCaptor<GoodsDetailAd> captor = ArgumentCaptor.forClass(GoodsDetailAd.class);
		verify(adMapper).insert(captor.capture());
		assertEquals(GoodsDetailAdAdminService.SCOPE_ALL, captor.getValue().getGoodsScope());
	}

	@Test
	void create_specifiedSku_insertsSkuRelRow() {
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(50L, 501L), item(50L, 502L)));
		mockDetailAfterInsert();

		service.create(
				1L,
				"配送信息",
				GoodsDetailAdAdminService.POSITION_BUY_BUTTON_TOP,
				"https://cdn.example.com/ad.jpg",
				"",
				null,
				null,
				GoodsDetailAdAdminService.SCOPE_SPECIFIED,
				0,
				List.of(new RelGoodsInput(50L, List.of(501L), false)));

		ArgumentCaptor<GoodsDetailAdRelGoods> captor = ArgumentCaptor.forClass(GoodsDetailAdRelGoods.class);
		verify(relGoodsMapper).insert(captor.capture());
		assertEquals(50L, captor.getValue().getGoodsId());
		assertEquals(501L, captor.getValue().getItemId());
	}

	@Test
	void create_specifiedSku_rejectsSkuOfOtherGoods() {
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(50L, 501L)));

		assertThrows(
				BadRequestException.class,
				() ->
						service.create(
								1L,
								"配送信息",
								GoodsDetailAdAdminService.POSITION_BUY_BUTTON_TOP,
								"https://cdn.example.com/ad.jpg",
								null,
								null,
								null,
								GoodsDetailAdAdminService.SCOPE_SPECIFIED,
								0,
								List.of(new RelGoodsInput(50L, List.of(999L), false))));
	}

	@Test
	void create_rejectsInvalidPositionAndBadValidity() {
		assertThrows(
				BadRequestException.class,
				() ->
						service.create(1L, "x", "footer", "https://cdn.example.com/a.jpg", null, null, null, 0, 0, List.of()));
		assertThrows(
				BadRequestException.class,
				() ->
						service.create(
								1L,
								"x",
								GoodsDetailAdAdminService.POSITION_NAVERPAY_TOP,
								"https://cdn.example.com/a.jpg",
								null,
								200L,
								100L,
								0,
								0,
								List.of()));
	}

	@Test
	void updateStatus_unpublishedCannotGoOffline() {
		GoodsDetailAd ad = new GoodsDetailAd();
		ad.setId(1001L);
		ad.setCompanyId(1L);
		ad.setStatus(GoodsDetailAdAdminService.STATUS_UNPUBLISHED);
		when(adMapper.selectOne(any())).thenReturn(ad);

		assertThrows(
				BadRequestException.class,
				() -> service.updateStatus(1L, 1001L, GoodsDetailAdAdminService.STATUS_OFFLINE));
	}

	/** create/update 末尾回查 detail：让 selectOne/selectList 有返回值。 */
	private void mockDetailAfterInsert() {
		when(adMapper.insert(any(GoodsDetailAd.class)))
				.thenAnswer(
						inv -> {
							GoodsDetailAd ad = inv.getArgument(0);
							ad.setId(1001L);
							return 1;
						});
		GoodsDetailAd saved = new GoodsDetailAd();
		saved.setId(1001L);
		saved.setCompanyId(1L);
		saved.setName("ad");
		saved.setPosition(GoodsDetailAdAdminService.POSITION_NAVERPAY_TOP);
		saved.setImageUrl("https://cdn.example.com/ad.jpg");
		saved.setGoodsScope(GoodsDetailAdAdminService.SCOPE_ALL);
		saved.setSort(0);
		saved.setStatus(GoodsDetailAdAdminService.STATUS_UNPUBLISHED);
		when(adMapper.selectOne(any())).thenReturn(saved);
		when(relGoodsMapper.selectList(any())).thenReturn(List.of());
	}

	private static Items item(long goodsId, long itemId) {
		Items item = new Items();
		item.setGoodsId(goodsId);
		item.setItemId(itemId);
		item.setCompanyId(1L);
		return item;
	}
}
