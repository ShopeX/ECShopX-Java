package cn.shopex.ecshopx.goods.service.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigGoodsIdResolver;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleDisplayService;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleEmbedGoodsIdResolver;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10967 C 端列表/详情挂载 presale。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WxappGoodsPresaleEnricherTest {

	private static final long COMPANY_ID = 38L;

	@Mock GoodsPresaleDisplayService displayService;
	@Mock ItemsRepository itemsRepository;
	@Mock GoodsPresaleEmbedGoodsIdResolver goodsPresaleEmbedGoodsIdResolver;

	@Mock GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver;

	WxappGoodsPresaleEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher = new WxappGoodsPresaleEnricher(
				displayService, itemsRepository, goodsPresaleEmbedGoodsIdResolver, goodsPresaleConfigGoodsIdResolver);
		when(goodsPresaleConfigGoodsIdResolver.resolveActiveConfigGoodsId(anyLong(), any())).thenReturn(0L);
	}

	@Test
	void enrichListRowsDelegatesWithGoodsIdOnRow() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", 100L);
		List<Map<String, Object>> rows = List.of(row);

		enricher.enrichListRows(COMPANY_ID, rows);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<java.util.function.BiFunction<Long, Map<String, Object>, Long>> resolver =
				ArgumentCaptor.forClass(java.util.function.BiFunction.class);
		verify(displayService).applyPresaleToListRows(eq(COMPANY_ID), eq(rows), any(Integer.class), resolver.capture());
		assertThat(resolver.getValue().apply(COMPANY_ID, row)).isEqualTo(100L);
	}

	@Test
	void resolveGoodsIdFallsBackToItemId() {
		Items it = new Items();
		it.setGoodsId(2002L);
		when(itemsRepository.getByItemIdAndCompany(8240L, COMPANY_ID)).thenReturn(it);

		Map<String, Object> row = Map.of("item_id", 8240L);
		assertThat(enricher.resolveGoodsId(COMPANY_ID, row)).isEqualTo(2002L);
	}

	@Test
	void resolveGoodsIdSupplierRowUsesEmbedResolver() {
		when(goodsPresaleEmbedGoodsIdResolver.resolveForEmbedSave(38L, 9001L, "supplier")).thenReturn(5500L);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 8240L);
		row.put("supplier_id", 12L);
		row.put("supplier_item_id", 9001L);

		assertThat(enricher.resolveGoodsId(38L, row)).isEqualTo(5500L);
	}

	@Test
	void resolveGoodsIdPrefersConfigGoodsIdOverMallGoodsId() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", 10667L);
		row.put("item_id", 10667L);
		row.put("supplier_item_id", 499L);
		when(goodsPresaleConfigGoodsIdResolver.resolveActiveConfigGoodsId(141L, row)).thenReturn(10665L);

		assertThat(enricher.resolveGoodsId(141L, row)).isEqualTo(10665L);
	}

	@Test
	void enrichDetailSkipsEmptyStub() {
		enricher.enrichDetail(COMPANY_ID, Map.of("item_id", 0L));
		verify(displayService, org.mockito.Mockito.never())
				.applyPresaleToDetail(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong(),
						org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.any());
	}
}
