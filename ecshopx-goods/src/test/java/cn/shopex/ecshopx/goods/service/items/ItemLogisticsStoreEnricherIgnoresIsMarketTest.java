package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.service.DistributorDeliveryCapabilityService;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemLogisticsStoreEnricherIgnoresIsMarketTest {

	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock DistributorDeliveryCapabilityService distributorDeliveryCapabilityService;
	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	ItemLogisticsStoreEnricher enricher;

	@BeforeEach
	void setUp() {
		enricher =
				new ItemLogisticsStoreEnricher(
						itemsRepository,
						supplierItemsRepository,
						distributorDeliveryCapabilityService,
						itemsCategoryDistributorIdResolver);
	}

	@Test
	void resolveLogisticsStore_returnsRawStoreWhenIsMarketOff() {
		SupplierItems si = new SupplierItems();
		si.setItemId(282L);
		si.setStore(77);
		si.setIsMarket(0);
		when(supplierItemsRepository.getByItemIdAndCompany(282L, 38L)).thenReturn(si);

		Items item = new Items();
		item.setSupplierItemId(282);

		assertThat(enricher.resolveLogisticsStore(38L, item)).isEqualTo(77);
	}
}
