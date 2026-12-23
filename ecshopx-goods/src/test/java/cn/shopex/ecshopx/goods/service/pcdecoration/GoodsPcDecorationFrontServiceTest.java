package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.faq.GoodsFaqFrontService;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;

class GoodsPcDecorationFrontServiceTest {

	private GoodsPcDecorationRepository decorationRepository;
	private ItemsRepository itemsRepository;
	private ItemsMapper itemsMapper;
	private GoodsFaqFrontService faqFrontService;
	private ItemRelAttributesRepository itemRelAttributesRepository;
	private ItemsAttributesRepository itemsAttributesRepository;
	private ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	private GoodsExtConfigService goodsExtConfigService;
	private StringRedisTemplate redisTemplate;
	private GoodsPcDecorationFrontService frontService;

	@BeforeEach
	void setUp() {
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Items.class);
		decorationRepository = mock(GoodsPcDecorationRepository.class);
		itemsRepository = mock(ItemsRepository.class);
		itemsMapper = mock(ItemsMapper.class);
		faqFrontService = mock(GoodsFaqFrontService.class);
		itemRelAttributesRepository = mock(ItemRelAttributesRepository.class);
		itemsAttributesRepository = mock(ItemsAttributesRepository.class);
		itemsAttributeValuesRepository = mock(ItemsAttributeValuesRepository.class);
		goodsExtConfigService = mock(GoodsExtConfigService.class);
		redisTemplate = mock(StringRedisTemplate.class);

		ObjectMapper objectMapper = new ObjectMapper();
		GoodsPcDecorationCacheService cacheService =
				new GoodsPcDecorationCacheService(redisTemplate, objectMapper);
		GoodsPcDecorationEnricher enricher =
				new GoodsPcDecorationEnricher(
						itemsMapper,
						faqFrontService,
						itemRelAttributesRepository,
						itemsAttributesRepository,
						itemsAttributeValuesRepository,
						goodsExtConfigService,
						objectMapper);
		frontService =
				new GoodsPcDecorationFrontService(
						decorationRepository,
						itemsRepository,
						goodsExtConfigService,
						cacheService,
						enricher,
						objectMapper);
	}

	@Test
	void getFrontDecoration_isolatesFailingWidgetAndFallsBackToDbWhenRedisDown() {
		when(redisTemplate.opsForValue()).thenThrow(new RedisConnectionFailureException("redis down"));

		Items currentSku = new Items();
		currentSku.setItemId(5001L);
		currentSku.setGoodsId(1001L);
		currentSku.setDefaultItemId(5001L);
		currentSku.setApproveStatus("onsale");
		when(itemsRepository.getByItemIdAndCompany(5001L, 1L)).thenReturn(currentSku);

		String widgetsJson =
				"""
				[
				  {"id":"w_ext","type":"external_page","title":"专题","visible":true,"config":{"min_height":600},"data":{"url":"https://static.example.com/p.html"}},
				  {"id":"w_cmp","type":"goods_compare","title":"对比","visible":true,"config":{"show_price":true},"data":{"goods_ids":[1001,1002],"rows":[{"label":"防水","values":{"1001":"IP68","1002":"IP55"}}]}},
				  {"id":"w_faq","type":"faq","title":"常见问题","visible":true,"config":{},"data":{}},
				  {"id":"w_param","type":"item_params","title":"规格参数","visible":true,"config":{"columns":2},"data":{}},
				  {"id":"w_rate","type":"trade_rate","title":"商品评价","visible":true,"config":{"page_size":10},"data":{}}
				]
				""";
		GoodsPcDecoration dbRow = new GoodsPcDecoration();
		dbRow.setCompanyId(1L);
		dbRow.setGoodsId(1001L);
		dbRow.setDistributorId(0L);
		dbRow.setIsEnabled(1);
		dbRow.setVersion(5);
		dbRow.setWidgetCount(5);
		dbRow.setWidgetsJson(widgetsJson);
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(dbRow);

		// FAQ 服务模拟数据库超时异常 -> 仅 faq 挂件静默降级隐藏，不拖垮整页
		when(faqFrontService.listForFront(eq(1L), eq(1001L), any(), any()))
				.thenThrow(new RuntimeException("faq db timeout"));

		// 对比商品批量一次查询
		Items cmp1 = new Items();
		cmp1.setItemId(5001L);
		cmp1.setGoodsId(1001L);
		cmp1.setIsDefault(true);
		cmp1.setItemName("OpenRun Pro 2");
		cmp1.setPics("[\"https://cdn.example.com/p1.jpg\"]");
		cmp1.setPrice(129800);
		cmp1.setApproveStatus("onsale");

		Items cmp2 = new Items();
		cmp2.setItemId(5008L);
		cmp2.setGoodsId(1002L);
		cmp2.setIsDefault(true);
		cmp2.setItemName("OpenRun");
		cmp2.setPics("[\"https://cdn.example.com/p2.jpg\"]");
		cmp2.setPrice(89800);
		cmp2.setApproveStatus("onsale");
		when(itemsMapper.selectList(any())).thenReturn(List.of(cmp1, cmp2));
		when(goodsExtConfigService.mapUrlKeyByGoodsIds(eq(1L), any()))
				.thenReturn(Map.of(1001L, "openrun-pro-2"));

		// 商品参数（支持自定义属性值）
		ItemRelAttributes relParam = new ItemRelAttributes();
		relParam.setCompanyId(1L);
		relParam.setItemId(5001L);
		relParam.setAttributeId(101L);
		relParam.setAttributeType("item_params");
		relParam.setCustomAttributeValue("30.3g");
		when(itemRelAttributesRepository.listByCompanyItemIdsAndAttributeType(1L, List.of(5001L), "item_params"))
				.thenReturn(List.of(relParam));
		ItemsAttributes attrDef = new ItemsAttributes();
		attrDef.setAttributeId(101L);
		attrDef.setAttributeName("重量");
		when(itemsAttributesRepository.listByCompanyAndAttributeIdsIn(eq(1L), any()))
				.thenReturn(List.of(attrDef));

		Map<String, Object> out = frontService.getFrontDecoration(1L, "5001", null, 0L);

		assertThat(out.get("enabled")).isEqualTo(true);
		assertThat(out.get("goods_id")).isEqualTo(1001L);
		assertThat(out.get("default_item_id")).isEqualTo(5001L);
		assertThat(out.get("version")).isEqualTo(5);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> widgets = (List<Map<String, Object>>) out.get("widgets");
		// faq 异常被沙箱隔离隐藏，其余 4 个挂件正常输出
		assertThat(widgets).extracting(w -> w.get("type"))
				.containsExactly("external_page", "goods_compare", "item_params", "trade_rate");

		Map<String, Object> cmpWidget = widgets.get(1);
		@SuppressWarnings("unchecked")
		Map<String, Object> cmpPayload = (Map<String, Object>) cmpWidget.get("payload");
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> products = (List<Map<String, Object>>) cmpPayload.get("products");
		assertThat(products).hasSize(2);
		assertThat(products.get(0).get("url_key")).isEqualTo("openrun-pro-2");
		assertThat(products.get(0).get("is_current")).isEqualTo(true);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> cmpRows = (List<Map<String, Object>>) cmpPayload.get("rows");
		assertThat(cmpRows.get(0).get("values")).isEqualTo(List.of("IP68", "IP55"));

		Map<String, Object> rateWidget = widgets.get(3);
		assertThat(rateWidget.get("lazy")).isEqualTo(true);
		assertThat(rateWidget.get("payload")).isNull();
	}

	@Test
	void getFrontDecoration_supportsUrlKeySlugResolution() {
		when(goodsExtConfigService.findGoodsIdByUrlKey(1L, "openrun-pro-2")).thenReturn(1001L);
		Items defSku = new Items();
		defSku.setItemId(5001L);
		defSku.setGoodsId(1001L);
		defSku.setDefaultItemId(5001L);
		when(itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(1001L, 1L)).thenReturn(defSku);
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(null);

		Map<String, Object> out = frontService.getFrontDecoration(1L, "openrun-pro-2", null, 0L);

		assertThat(out.get("enabled")).isEqualTo(false);
		assertThat(out.get("goods_id")).isEqualTo(1001L);
		assertThat(out.get("widgets")).isEqualTo(List.of());
		verify(goodsExtConfigService).findGoodsIdByUrlKey(1L, "openrun-pro-2");
	}
}
