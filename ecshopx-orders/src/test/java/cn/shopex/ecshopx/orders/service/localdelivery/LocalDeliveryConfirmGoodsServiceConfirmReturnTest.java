package cn.shopex.ecshopx.orders.service.localdelivery;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.localdelivery.DadaLocalDeliveryConfirmGoodsPort;
import cn.shopex.ecshopx.common.port.localdelivery.ShansongLocalDeliveryConfirmGoodsPort;
import cn.shopex.ecshopx.orders.domain.NormalOrdersRelDada;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelDadaMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalDeliveryConfirmGoodsServiceConfirmReturnTest {

	@Mock private NormalOrdersRelDadaMapper normalOrdersRelDadaMapper;
	@Mock private DadaLocalDeliveryConfirmGoodsPort dadaLocalDeliveryConfirmGoodsPort;
	@Mock private ShansongLocalDeliveryConfirmGoodsPort shansongLocalDeliveryConfirmGoodsPort;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersRelDada.class);
	}

	@Test
	void confirmGoodsReturnDoesNotDeductBookStock() {
		NormalOrdersRelDada row = new NormalOrdersRelDada();
		row.setCompanyId(1L);
		row.setOrderId(100L);
		row.setDadaStatus(9);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(row);

		LocalDeliveryConfirmGoodsService service =
				new LocalDeliveryConfirmGoodsService(
						normalOrdersRelDadaMapper,
						dadaLocalDeliveryConfirmGoodsPort,
						shansongLocalDeliveryConfirmGoodsPort,
						"dada");
		service.confirmGoods(1L, "100");

		verify(dadaLocalDeliveryConfirmGoodsPort).confirmGoods(1L, "100");
	}
}
