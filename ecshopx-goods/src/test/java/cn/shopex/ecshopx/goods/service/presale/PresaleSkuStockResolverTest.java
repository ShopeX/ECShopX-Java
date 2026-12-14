package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PresaleSkuStockResolverTest {

	private static final long COMPANY = 38L;

	@Mock SupplierItemsRepository supplierItemsRepository;

	PresaleSkuStockResolver resolver;

	@BeforeEach
	void setUp() {
		resolver = new PresaleSkuStockResolver(supplierItemsRepository);
	}

	@Test
	void resolve_platformPresaleStock() {
		Items sku = new Items();
		sku.setPresaleStock(9);
		assertThat(resolver.resolve(COMPANY, sku)).isEqualTo(9);
	}

	@Test
	void resolve_supplierFallbackWhenPlatformNull() {
		Items sku = new Items();
		sku.setSupplierItemId(501);
		SupplierItems sup = new SupplierItems();
		sup.setPresaleStock(4);
		when(supplierItemsRepository.getByItemIdAndCompany(501L, COMPANY)).thenReturn(sup);
		assertThat(resolver.resolve(COMPANY, sku)).isEqualTo(4);
	}
}