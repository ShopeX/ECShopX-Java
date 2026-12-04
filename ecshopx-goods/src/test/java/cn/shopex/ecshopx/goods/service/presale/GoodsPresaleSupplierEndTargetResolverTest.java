package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsPresaleSupplierEndTargetResolverTest {

	private static final long COMPANY = 38L;
	private static final long PLATFORM_GOODS_ID = 9000L;

	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock ItemsRepository itemsRepository;

	GoodsPresaleSupplierEndTargetResolver resolver;

	@BeforeEach
	void setUp() {
		resolver = new GoodsPresaleSupplierEndTargetResolver(supplierItemsRepository, itemsRepository);
	}

	@Test
	void resolvesSupplierSkusViaPlatformGoodsIdBridge() {
		when(supplierItemsRepository.listByCompanyAndPresaleProductKey(COMPANY, PLATFORM_GOODS_ID))
				.thenReturn(List.of());

		Items platform = new Items();
		platform.setSupplierItemId(701);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY, PLATFORM_GOODS_ID, false))
				.thenReturn(List.of(platform));

		SupplierItems sku = new SupplierItems();
		sku.setItemId(701L);
		sku.setGoodsId(500L);
		when(supplierItemsRepository.getByItemIdAndCompany(701L, COMPANY)).thenReturn(sku);
		SupplierItems sibling = new SupplierItems();
		sibling.setItemId(702L);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(COMPANY, 500L)).thenReturn(List.of(sku, sibling));

		assertThat(resolver.resolveSupplierItemIds(COMPANY, PLATFORM_GOODS_ID)).containsExactlyInAnyOrder(701L, 702L);
	}

	@Test
	void resolvesDirectSupplierProductKeyMatch() {
		SupplierItems row = new SupplierItems();
		row.setItemId(801L);
		row.setGoodsId(801L);
		when(supplierItemsRepository.listByCompanyAndPresaleProductKey(COMPANY, 801L)).thenReturn(List.of(row));
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY, 801L, false)).thenReturn(List.of());
		when(supplierItemsRepository.getByItemIdAndCompany(801L, COMPANY)).thenReturn(row);
		when(supplierItemsRepository.listByCompanyIdAndGoodsId(COMPANY, 801L)).thenReturn(List.of(row));

		assertThat(resolver.resolveSupplierItemIds(COMPANY, 801L)).containsExactly(801L);
	}
}