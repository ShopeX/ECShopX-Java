package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoodsPcDecorationValidatorTest {

	private IntroHtmlDataImageUploadService introImageUploadService;
	private GoodsPcDecorationValidator validator;

	@BeforeEach
	void setUp() {
		introImageUploadService = mock(IntroHtmlDataImageUploadService.class);
		when(introImageUploadService.replaceDataImageUrlsInIntro(anyString(), anyLong()))
				.thenAnswer(inv -> inv.getArgument(0, String.class).replace("data:image/png;base64,AAA", "https://cdn.example.com/1.png"));
		validator = new GoodsPcDecorationValidator(new ObjectMapper(), introImageUploadService);
	}

	@Test
	void validateAndNormalize_supportsAllSevenWidgetsAndNormalizesIds() {
		List<Map<String, Object>> raw = List.of(
				Map.of(
						"type", "external_page",
						"title", "产品专题",
						"visible", true,
						"config", Map.of("min_height", 800),
						"data", Map.of("url", "https://static.example.com/a.html")),
				Map.of(
						"id", "w_rich",
						"type", "rich_text",
						"data", Map.of("content", "<img src=\"data:image/png;base64,AAA\"/>")),
				Map.of(
						"type", "goods_compare",
						"data", Map.of(
								"goods_ids", List.of(1001, "1002", 1001),
								"rows", List.of(Map.of("label", "续航", "values", Map.of("1001", "36h", "1002", "24h"))))),
				Map.of("type", "faq"),
				Map.of(
						"type", "hotzone_image",
						"data", Map.of(
								"img_url", "https://cdn.example.com/banner.jpg",
								"zones", List.of(Map.of("x", 10, "y", 20, "w", 30, "h", 40, "link_url", "https://example.com")))),
				Map.of("type", "item_params"),
				Map.of("type", "trade_rate", "config", Map.of("page_size", 10)));

		GoodsPcDecorationValidator.ValidatedWidgets out = validator.validateAndNormalize(1L, raw);

		assertThat(out.count()).isEqualTo(7);
		assertThat(out.widgets()).hasSize(7);
		assertThat(out.widgets().get(0).get("id")).isEqualTo("w_1");
		@SuppressWarnings("unchecked")
		Map<String, Object> richData = (Map<String, Object>) out.widgets().get(1).get("data");
		assertThat(richData.get("content")).isEqualTo("<img src=\"https://cdn.example.com/1.png\"/>");
		@SuppressWarnings("unchecked")
		Map<String, Object> cmpData = (Map<String, Object>) out.widgets().get(2).get("data");
		assertThat(cmpData.get("goods_ids")).isEqualTo(List.of(1001L, 1002L));
	}

	@Test
	void validateAndNormalize_rejectsInvalidExternalUrlAndHotzoneBounds() {
		assertThatThrownBy(() -> validator.validateAndNormalize(
						1L,
						List.of(Map.of("type", "external_page", "data", Map.of("url", "javascript:alert(1)")))))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("http");

		assertThatThrownBy(() -> validator.validateAndNormalize(
						1L,
						List.of(Map.of(
								"type", "hotzone_image",
								"data", Map.of(
										"img_url", "https://cdn.example.com/a.jpg",
										"zones", List.of(Map.of("x", -5, "y", 10, "w", 20, "h", 20)))))))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("热区");
	}

	@Test
	void validateAndNormalize_rejectsExceedingMaxWidgetsCount() {
		List<Map<String, Object>> tooMany = new ArrayList<>();
		for (int i = 0; i < 31; i++) {
			tooMany.add(Map.of("type", "faq"));
		}
		assertThatThrownBy(() -> validator.validateAndNormalize(1L, tooMany))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("30");
	}
}
