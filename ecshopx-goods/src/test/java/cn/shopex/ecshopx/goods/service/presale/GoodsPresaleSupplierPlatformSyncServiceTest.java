package cn.shopex.ecshopx.goods.service.presale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsPresaleSupplierPlatformSyncServiceTest {

	private static final long COMPANY_ID = 141L;
	private static final long SUPPLIER_SPU = 5001L;
	private static final long PLATFORM_SPU = 10665L;

	@Mock GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	@InjectMocks GoodsPresaleSupplierPlatformSyncService service;

	@Test
	void copy_createsPlatformRowFromSupplier() {
		GoodsPresaleConfig source = new GoodsPresaleConfig();
		source.setEnabled(true);
		source.setPresaleType("deposit");
		source.setDepositStart(1);
		source.setDepositEnd(2);
		when(goodsPresaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, SUPPLIER_SPU)).thenReturn(source);
		when(goodsPresaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, PLATFORM_SPU)).thenReturn(null);

		service.copySupplierConfigToPlatformGoods(COMPANY_ID, SUPPLIER_SPU, PLATFORM_SPU);

		ArgumentCaptor<GoodsPresaleConfig> captor = ArgumentCaptor.forClass(GoodsPresaleConfig.class);
		verify(goodsPresaleConfigRepository).save(captor.capture());
		GoodsPresaleConfig saved = captor.getValue();
		org.assertj.core.api.Assertions.assertThat(saved.getGoodsId()).isEqualTo(PLATFORM_SPU);
		org.assertj.core.api.Assertions.assertThat(saved.getEnabled()).isTrue();
		org.assertj.core.api.Assertions.assertThat(saved.getPresaleType()).isEqualTo("deposit");
	}

	@Test
	void copy_noSupplierConfig_skips() {
		when(goodsPresaleConfigRepository.findByCompanyAndGoods(COMPANY_ID, SUPPLIER_SPU)).thenReturn(null);

		service.copySupplierConfigToPlatformGoods(COMPANY_ID, SUPPLIER_SPU, PLATFORM_SPU);

		verify(goodsPresaleConfigRepository, never()).save(any());
	}
}