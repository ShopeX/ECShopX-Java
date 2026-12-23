package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;

class GoodsPcDecorationFrontServiceTest {

	private GoodsPcDecorationRepository decorationRepository;
	private ItemsRepository itemsRepository;
	private GoodsExtConfigService goodsExtConfigService;
	private StringRedisTemplate redisTemplate;
	private GoodsPcDecorationFrontService frontService;

	@BeforeEach
	void setUp() {
		decorationRepository = mock(GoodsPcDecorationRepository.class);
		itemsRepository = mock(ItemsRepository.class);
		goodsExtConfigService = mock(GoodsExtConfigService.class);
		redisTemplate = mock(StringRedisTemplate.class);

		ObjectMapper objectMapper = new ObjectMapper();
		GoodsPcDecorationCacheService cacheService =
				new GoodsPcDecorationCacheService(redisTemplate, objectMapper);
		frontService =
				new GoodsPcDecorationFrontService(
						decorationRepository,
						itemsRepository,
						goodsExtConfigService,
						cacheService,
						objectMapper);
	}

	@Test
	void getFrontDecoration_decodesFrontendComponentArrayAsIsAndFallsBackToDbWhenRedisDown() {
		when(redisTemplate.opsForValue()).thenThrow(new RedisConnectionFailureException("redis down"));

		Items currentSku = new Items();
		currentSku.setItemId(5001L);
		currentSku.setGoodsId(1001L);
		currentSku.setDefaultItemId(5001L);
		currentSku.setApproveStatus("onsale");
		when(itemsRepository.getByItemIdAndCompany(5001L, 1L)).thenReturn(currentSku);

		String rawConfig =
				"[{\"name\":\"slider\",\"base\":{\"outerMargin\":{\"paddedt\":32}},\"config\":{\"interval\":3000},\"data\":[{\"imgUrl\":\"https://cdn.example.com/1.jpg\"}]},{\"name\":\"imgHotzone\",\"config\":{\"imgUrl\":\"https://cdn.example.com/2.jpg\"}}]";
		GoodsPcDecoration dbRow = new GoodsPcDecoration();
		dbRow.setCompanyId(1L);
		dbRow.setGoodsId(1001L);
		dbRow.setDistributorId(0L);
		dbRow.setIsEnabled(1);
		dbRow.setVersion(5);
		dbRow.setWidgetCount(2);
		dbRow.setWidgetsJson(rawConfig);
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(dbRow);

		Map<String, Object> out = frontService.getFrontDecoration(1L, "5001", null, 0L);

		assertThat(out.get("enabled")).isEqualTo(true);
		assertThat(out.get("goods_id")).isEqualTo(1001L);
		assertThat(out.get("default_item_id")).isEqualTo(5001L);
		assertThat(out.get("version")).isEqualTo(5);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> configList = (List<Map<String, Object>>) out.get("config");
		assertThat(configList).hasSize(2);
		assertThat(configList.get(0).get("name")).isEqualTo("slider");
		assertThat(configList.get(1).get("name")).isEqualTo("imgHotzone");
	}

	@Test
	void getFrontDecoration_fallsBackFromDistributorToPlatformAndSupportsUrlKey() {
		when(goodsExtConfigService.findGoodsIdByUrlKey(1L, "openrun-pro-2")).thenReturn(1001L);
		Items defSku = new Items();
		defSku.setItemId(5001L);
		defSku.setGoodsId(1001L);
		defSku.setDefaultItemId(5001L);
		when(itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(1001L, 1L)).thenReturn(defSku);

		// 店铺 88 未配置，自动回退平台 0
		when(decorationRepository.findByKey(1L, 1001L, 88L)).thenReturn(null);
		GoodsPcDecoration platformRow = new GoodsPcDecoration();
		platformRow.setCompanyId(1L);
		platformRow.setGoodsId(1001L);
		platformRow.setDistributorId(0L);
		platformRow.setIsEnabled(1);
		platformRow.setVersion(2);
		platformRow.setWidgetsJson("[{\"name\":\"film\"}]");
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(platformRow);

		Map<String, Object> out = frontService.getFrontDecoration(1L, "openrun-pro-2", null, 88L);

		assertThat(out.get("enabled")).isEqualTo(true);
		assertThat(out.get("goods_id")).isEqualTo(1001L);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> configList = (List<Map<String, Object>>) out.get("config");
		assertThat(configList).hasSize(1);
		assertThat(configList.get(0).get("name")).isEqualTo("film");
		verify(goodsExtConfigService).findGoodsIdByUrlKey(1L, "openrun-pro-2");
	}
}
