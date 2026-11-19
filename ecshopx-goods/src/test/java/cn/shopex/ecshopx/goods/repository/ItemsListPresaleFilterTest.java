package cn.shopex.ecshopx.goods.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ItemsListPresaleFilterTest {

	@Test
	void resolvePresaleGoodsFilter_isPresaleOne() {
		Map<String, Object> p = Map.of("is_presale", "1");
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(p)).isEqualTo(1);
	}

	@Test
	void resolvePresaleGoodsFilter_isPresaleZero() {
		Map<String, Object> p = Map.of("is_presale", 0);
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(p)).isEqualTo(0);
	}

	@Test
	void resolvePresaleGoodsFilter_excludePresaleEquivalentToZero() {
		Map<String, Object> p = Map.of("exclude_presale", "1");
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(p)).isEqualTo(0);
	}

	@Test
	void resolvePresaleGoodsFilter_isPresaleWinsOverExclude() {
		LinkedHashMap<String, Object> p = new LinkedHashMap<>();
		p.put("is_presale", "1");
		p.put("exclude_presale", "1");
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(p)).isEqualTo(1);
	}

	@Test
	void resolvePresaleGoodsFilter_invalidIgnored() {
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(Map.of("is_presale", "2"))).isNull();
		assertThat(ItemsListQueryRepository.resolvePresaleGoodsFilter(Map.of())).isNull();
	}
}