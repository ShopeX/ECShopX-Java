package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import java.util.List;
import org.junit.jupiter.api.Test;

class GoodsListHasStockPolicyTest {

	private record Line(long store, String approveStatus) implements GoodsListHasStockPolicy.SkuStoreLine {}

	@Test
	void nonPresaleWindow_usesStore() {
		assertThat(GoodsListHasStockPolicy.hasStockForListSort(false, 0, List.of(new Line(0, "onsale")))).isFalse();
		assertThat(GoodsListHasStockPolicy.hasStockForListSort(false, 0, List.of(new Line(1, "onsale")))).isTrue();
		assertThat(GoodsListHasStockPolicy.hasStockForListSort(false, 99, List.of(new Line(0, "onsale")))).isFalse();
	}

	@Test
	void presalePaymentWindow_usesPresaleStockOnly() {
		assertThat(GoodsListHasStockPolicy.hasStockForListSort(true, 5, List.of(new Line(0, "onsale")))).isTrue();
		assertThat(GoodsListHasStockPolicy.hasStockForListSort(true, 0, List.of(new Line(99, "onsale")))).isFalse();
	}

	@Test
	void presalePaymentInProgress_matchesFullWindow() {
		GoodsPresaleConfig config = new GoodsPresaleConfig();
		config.setEnabled(true);
		config.setEndStatus("running");
		config.setPresaleType("full");
		config.setFullStart(100);
		config.setFullEnd(200);
		assertThat(GoodsListHasStockPolicy.presalePaymentInProgress(config, 99)).isFalse();
		assertThat(GoodsListHasStockPolicy.presalePaymentInProgress(config, 150)).isTrue();
		assertThat(GoodsListHasStockPolicy.presalePaymentInProgress(config, 201)).isFalse();
	}
}