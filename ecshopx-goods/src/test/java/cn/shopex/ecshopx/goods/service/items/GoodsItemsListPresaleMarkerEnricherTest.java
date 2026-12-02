package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsItemsListPresaleMarkerEnricherTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsPresaleConfigRepository goodsPresaleConfigRepository;

	GoodsItemsListPresaleMarkerEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher = new GoodsItemsListPresaleMarkerEnricher(goodsPresaleConfigRepository);
	}

	@Test
	void nonPresaleRowGetsIsPresaleFalse() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(GOODS_ID))))
				.thenReturn(List.of());
		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row).containsEntry("is_presale", false).doesNotContainKeys("presale_type", "presale_status");
	}

	@Test
	void activeDepositConfigSetsMarkers() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		GoodsPresaleConfig cfg = new GoodsPresaleConfig();
		cfg.setGoodsId(GOODS_ID);
		cfg.setPresaleType("deposit");
		cfg.setDepositStart(now - 3600);
		cfg.setDepositEnd(now + 3600);
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("goods_id", GOODS_ID);
		when(goodsPresaleConfigRepository.findActivePresaleConfigs(eq(COMPANY_ID), eq(Set.of(GOODS_ID))))
				.thenReturn(List.of(cfg));
		enricher.enrichListRows(COMPANY_ID, List.of(row));
		assertThat(row)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_status", "in_progress");
	}
}