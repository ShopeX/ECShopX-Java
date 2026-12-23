package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoodsPcDecorationAdminServiceTest {

	private GoodsPcDecorationRepository decorationRepository;
	private ItemsRepository itemsRepository;
	private GoodsPcDecorationCacheService cacheService;
	private IntroHtmlDataImageUploadService uploadService;
	private ObjectMapper objectMapper;
	private GoodsPcDecorationAdminService adminService;
	private GoodsPcDecorationAdminDetailEnricher detailEnricher;

	@BeforeEach
	void setUp() {
		decorationRepository = mock(GoodsPcDecorationRepository.class);
		itemsRepository = mock(ItemsRepository.class);
		cacheService = mock(GoodsPcDecorationCacheService.class);
		uploadService = mock(IntroHtmlDataImageUploadService.class);
		when(uploadService.replaceDataImageUrlsInIntro(anyString(), anyLong()))
				.thenAnswer(
						inv ->
								inv.getArgument(0, String.class)
										.replace("data:image/png;base64,AAA", "https://cdn.example.com/1.png"));
		objectMapper = new ObjectMapper();

		adminService =
				new GoodsPcDecorationAdminService(
						decorationRepository, itemsRepository, cacheService, uploadService, objectMapper);
		detailEnricher = new GoodsPcDecorationAdminDetailEnricher(decorationRepository);
	}

	@Test
	void saveAndGetDecoration_preservesFrontendJsonStringVerbatimWithoutFilteringFields() {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		String frontendJson =
				"[{\"name\":\"slider\",\"base\":{\"outerMargin\":{\"paddedt\":32}},\"config\":{\"interval\":3000,\"dot\":true},\"data\":[{\"imgUrl\":\"https://cdn.example.com/s1.jpg\",\"overlaybuttom\":0,\"meber_tags\":[]}]},{\"name\":\"imgHotzone\",\"base\":{\"imgHeight\":312}}]";

		GoodsPcDecoration savedEntity = new GoodsPcDecoration();
		savedEntity.setIsEnabled(1);
		savedEntity.setVersion(1);
		savedEntity.setWidgetCount(2);
		savedEntity.setUpdated(1766460000);
		savedEntity.setWidgetsJson(frontendJson);
		when(decorationRepository.saveWithOptimisticLock(1L, 1001L, 0L, 1, frontendJson, 2, null))
				.thenReturn(savedEntity);
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(savedEntity);

		JsonNode reqBody = objectMapper.valueToTree(Map.of("config", frontendJson));
		Map<String, Object> saveRes = adminService.saveDecoration(1L, 1001L, 0L, reqBody);

		assertThat(saveRes.get("configured")).isEqualTo(true);
		assertThat(saveRes.get("widget_count")).isEqualTo(2);
		assertThat(saveRes.get("config")).isEqualTo(frontendJson);
		verify(cacheService).evictAfterCommit(1L, 1001L, 0L);

		Map<String, Object> getRes = adminService.getDecoration(1L, 1001L, 0L);
		assertThat(getRes.get("config")).isEqualTo(frontendJson);
		assertThat(getRes.get("version")).isEqualTo(1);
	}

	@Test
	void saveDecoration_supportsDirectJsonArrayAndReplacesBase64DataImages() throws Exception {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		JsonNode arrayConfigBody =
				objectMapper.readTree(
						"{\"config\":[{\"name\":\"content\",\"data\":{\"html\":\"<img src='data:image/png;base64,AAA'/>\"}}]}");
		String expectedSavedJson =
				"[{\"name\":\"content\",\"data\":{\"html\":\"<img src='https://cdn.example.com/1.png'/>\"}}]";

		GoodsPcDecoration savedEntity = new GoodsPcDecoration();
		savedEntity.setIsEnabled(1);
		savedEntity.setVersion(2);
		savedEntity.setWidgetCount(1);
		savedEntity.setWidgetsJson(expectedSavedJson);
		when(decorationRepository.saveWithOptimisticLock(1L, 1001L, 0L, 1, expectedSavedJson, 1, null))
				.thenReturn(savedEntity);

		Map<String, Object> res = adminService.saveDecoration(1L, 1001L, 0L, arrayConfigBody);
		assertThat(res.get("config")).isEqualTo(expectedSavedJson);
		assertThat(res.get("widget_count")).isEqualTo(1);
	}

	@Test
	void saveDecoration_rejectsWhenConfigFieldMissing() throws Exception {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		JsonNode legacyBody = objectMapper.readTree("{\"widgets\":[{\"name\":\"slider\"}]}");
		assertThatThrownBy(() -> adminService.saveDecoration(1L, 1001L, 0L, legacyBody))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("config");
	}

	@Test
	void detailEnricher_mountsLightweightStatusWithoutLoadingLargeJson() {
		GoodsPcDecoration configured = new GoodsPcDecoration();
		configured.setIsEnabled(1);
		configured.setWidgetCount(3);
		configured.setVersion(2);
		configured.setUpdated(1766460100);
		when(decorationRepository.findStatusOnly(1L, 1001L, 0L)).thenReturn(configured);

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", 1001L);
		detail.put("distributor_id", 0L);

		detailEnricher.applyToAdminDetail(1L, detail);
		@SuppressWarnings("unchecked")
		Map<String, Object> status = (Map<String, Object>) detail.get("pc_decoration_status");
		assertThat(status).isNotNull();
		assertThat(status.get("configured")).isEqualTo(true);
		assertThat(status.get("widget_count")).isEqualTo(3);
		verify(decorationRepository, never()).findByKey(anyLong(), anyLong(), anyLong());
	}
}
