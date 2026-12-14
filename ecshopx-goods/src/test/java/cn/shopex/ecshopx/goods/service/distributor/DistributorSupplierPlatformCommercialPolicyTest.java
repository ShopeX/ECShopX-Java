package cn.shopex.ecshopx.goods.service.distributor;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.goods.domain.Items;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DistributorSupplierPlatformCommercialPolicyTest {

	@Test
	void isSupplierPlatformSku_itemsSupplierId() {
		Items it = new Items();
		it.setSupplierId(9);
		assertThat(DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(it)).isTrue();
	}

	@Test
	void isSupplierPlatformSku_itemsSupplierItemId() {
		Items it = new Items();
		it.setSupplierItemId(42);
		assertThat(DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(it)).isTrue();
	}

	@Test
	void isSupplierPlatformSku_mapRow() {
		assertThat(DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(Map.of("supplier_id", 1)))
				.isTrue();
		assertThat(DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(Map.of("supplier_item_id", 2)))
				.isTrue();
		assertThat(DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(Map.of())).isFalse();
	}
}