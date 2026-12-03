package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsPresaleEmbedGoodsIdResolverTest {

	private static final long COMPANY = 141L;
	private static final long ITEM = 499L;

	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;

	private GoodsPresaleEmbedGoodsIdResolver resolver;

	@BeforeEach
	void setUp() {
		resolver = new GoodsPresaleEmbedGoodsIdResolver(itemsRepository, supplierItemsRepository);
	}

	@Test
	void supplierOperatorUsesSupplierGoodsIdNotPlatformTable() {
		SupplierItems si = new SupplierItems();
		si.setItemId(ITEM);
		si.setGoodsId(7101L);
		when(supplierItemsRepository.getByItemIdAndCompany(eq(ITEM), eq(COMPANY))).thenReturn(si);

		assertThat(resolver.resolveForEmbedSave(COMPANY, ITEM, "supplier")).isEqualTo(7101L);
	}

	@Test
	void supplierOperatorFallsBackToDefaultItemId() {
		SupplierItems si = new SupplierItems();
		si.setItemId(ITEM);
		si.setGoodsId(0L);
		si.setDefaultItemId(7102L);
		when(supplierItemsRepository.getByItemIdAndCompany(eq(ITEM), eq(COMPANY))).thenReturn(si);

		assertThat(resolver.resolveForEmbedSave(COMPANY, ITEM, "supplier")).isEqualTo(7102L);
	}

	@Test
	void platformOperatorUsesItemsGoodsId() {
		Items it = new Items();
		it.setItemId(ITEM);
		it.setGoodsId(9000L);
		when(itemsRepository.findByItemId(ITEM)).thenReturn(it);

		assertThat(resolver.resolveForEmbedSave(COMPANY, ITEM, "platform")).isEqualTo(9000L);
	}

	@Test
	void supplierMissingRowReturnsZero() {
		when(supplierItemsRepository.getByItemIdAndCompany(eq(ITEM), eq(COMPANY))).thenReturn(null);

		assertThat(resolver.resolveForEmbedSave(COMPANY, ITEM, "supplier")).isZero();
	}
}