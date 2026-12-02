package cn.shopex.ecshopx.goods.service.members;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PresaleStartNoticeScheduleReadPortImplTest {

	@Mock private GoodsPresaleConfigRepository presaleConfigRepository;

	@InjectMocks private PresaleStartNoticeScheduleReadPortImpl port;

	@Test
	void returnsFullStartWhenEnabledAndRunning() {
		GoodsPresaleConfig config = new GoodsPresaleConfig();
		config.setEnabled(true);
		config.setEndStatus("running");
		config.setPresaleType("full");
		config.setFullStart(1_765_000_000);
		when(presaleConfigRepository.findByCompanyAndGoods(38L, 10627L)).thenReturn(config);

		OptionalInt epoch = port.resolveScheduledSaleStartEpoch(38L, 10627L);

		assertThat(epoch).hasValue(1_765_000_000);
	}

	@Test
	void emptyWhenDisabled() {
		GoodsPresaleConfig config = new GoodsPresaleConfig();
		config.setEnabled(false);
		config.setEndStatus("running");
		config.setFullStart(1_765_000_000);
		when(presaleConfigRepository.findByCompanyAndGoods(1L, 2L)).thenReturn(config);

		assertThat(port.resolveScheduledSaleStartEpoch(1L, 2L)).isEmpty();
	}
}