package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoodsPcDecorationAdminServiceTest {

	private GoodsPcDecorationRepository decorationRepository;
	private ItemsRepository itemsRepository;
	private GoodsPcDecorationEnricher enricher;
	private GoodsPcDecorationCacheService cacheService;
	private GoodsPcDecorationAdminService adminService;
	private GoodsPcDecorationAdminDetailEnricher detailEnricher;

	@BeforeEach
	void setUp() {
		decorationRepository = mock(GoodsPcDecorationRepository.class);
		itemsRepository = mock(ItemsRepository.class);
		enricher = mock(GoodsPcDecorationEnricher.class);
		cacheService = mock(GoodsPcDecorationCacheService.class);
		ObjectMapper mapper = new ObjectMapper();
		IntroHtmlDataImageUploadService uploadService = mock(IntroHtmlDataImageUploadService.class);
		GoodsPcDecorationValidator validator = new GoodsPcDecorationValidator(mapper, uploadService);

		adminService =
				new GoodsPcDecorationAdminService(
						decorationRepository, itemsRepository, validator, enricher, cacheService, mapper);
		detailEnricher = new GoodsPcDecorationAdminDetailEnricher(decorationRepository);
	}

	@Test
	void getDecoration_returnsRawWidgetsAndResolvedPreviewSeparately() {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		defaultSku.setDefaultItemId(5001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		GoodsPcDecoration row = new GoodsPcDecoration();
		row.setCompanyId(1L);
		row.setGoodsId(1001L);
		row.setDistributorId(0L);
		row.setIsEnabled(1);
		row.setWidgetCount(2);
		row.setVersion(3);
		row.setUpdated(1766460000);
		row.setWidgetsJson("[{\"id\":\"w_1\",\"type\":\"faq\",\"title\":\"FAQ\",\"visible\":true,\"config\":{},\"data\":{}}]");
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(row);

		Map<String, Object> resolvedStub = Map.of(
				"compare_goods_map", Map.of(),
				"faqs", List.of(Map.of("id", 15L, "question", "Q1", "answer", "A1")),
				"item_params", List.of());
		when(enricher.buildAdminResolvedMap(eq(1L), eq(1001L), eq(5001L), any())).thenReturn(resolvedStub);

		Map<String, Object> res = adminService.getDecoration(1L, 1001L, 0L);

		assertThat(res.get("goods_id")).isEqualTo(1001L);
		assertThat(res.get("configured")).isEqualTo(true);
		assertThat(res.get("version")).isEqualTo(3);
		assertThat(res.get("widgets")).isInstanceOf(List.class);
		assertThat(res.get("resolved")).isEqualTo(resolvedStub);
	}

	@Test
	void syncOnGoodsSave_togglesIsEnabledWithoutDeletingDraftWhenSwitchingIntroMode() {
		when(decorationRepository.updateEnabledIfPresent(1L, 1001L, 0L, 0)).thenReturn(true);

		Map<String, Object> richTextParams = Map.of("intro", "<p>富文本详情</p>");
		adminService.syncOnGoodsSave(1L, 1001L, 0L, richTextParams);

		verify(decorationRepository).updateEnabledIfPresent(1L, 1001L, 0L, 0);
		verify(cacheService).evictAfterCommit(1L, 1001L, 0L);
		verify(decorationRepository, never()).deleteByCompanyAndGoodsId(anyLong(), anyLong());
	}

	@Test
	void detailEnricher_mountsLightweightStatusWithConfiguredFalseWhenWidgetCountIsZero() {
		GoodsPcDecoration emptySaved = new GoodsPcDecoration();
		emptySaved.setIsEnabled(1);
		emptySaved.setWidgetCount(0);
		emptySaved.setVersion(1);
		emptySaved.setUpdated(1766460000);
		when(decorationRepository.findStatusOnly(1L, 1001L, 0L)).thenReturn(emptySaved);

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", 1001L);
		detail.put("distributor_id", 0L);

		detailEnricher.applyToAdminDetail(1L, detail);

		@SuppressWarnings("unchecked")
		Map<String, Object> status = (Map<String, Object>) detail.get("pc_decoration_status");
		assertThat(status).isNotNull();
		assertThat(status.get("configured")).isEqualTo(false);
		assertThat(status.get("widget_count")).isEqualTo(0);

		GoodsPcDecoration configured = new GoodsPcDecoration();
		configured.setIsEnabled(1);
		configured.setWidgetCount(4);
		configured.setVersion(2);
		configured.setUpdated(1766460100);
		when(decorationRepository.findStatusOnly(1L, 1001L, 0L)).thenReturn(configured);

		detailEnricher.applyToAdminDetail(1L, detail);
		@SuppressWarnings("unchecked")
		Map<String, Object> status2 = (Map<String, Object>) detail.get("pc_decoration_status");
		assertThat(status2.get("configured")).isEqualTo(true);
		assertThat(status2.get("widget_count")).isEqualTo(4);
		verify(decorationRepository, never()).findByKey(anyLong(), anyLong(), anyLong());
		verify(decorationRepository, never()).saveWithOptimisticLock(anyLong(), anyLong(), anyLong(), anyInt(), any(), anyInt(), any());
	}
}
