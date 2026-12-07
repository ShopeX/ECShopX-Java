package cn.shopex.ecshopx.orders.service.offline;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OfflinePayment;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OfflinePaymentMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
@DisplayName("订单取消时待处理线下转账标记为已取消")
class OfflinePaymentMarkCanceledOnOrderCancelServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OfflinePayment.class);
	}

	@Mock OfflinePaymentMapper offlinePaymentMapper;
	@Mock NormalOrdersMapper normalOrdersMapper;

	@Test
	void markCanceledIfPending_updatesOfflinePaymentAndOrderRow() {
		OfflinePaymentMarkCanceledOnOrderCancelService svc =
				new OfflinePaymentMarkCanceledOnOrderCancelService(offlinePaymentMapper, normalOrdersMapper);
		svc.markCanceledIfPending(38L, 5454562000190261L);
		verify(offlinePaymentMapper, times(1)).update(any(), any());
		verify(normalOrdersMapper, times(1)).update(any(), any());
	}
}