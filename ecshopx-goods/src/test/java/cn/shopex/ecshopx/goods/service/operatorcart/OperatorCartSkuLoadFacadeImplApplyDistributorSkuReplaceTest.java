package cn.shopex.ecshopx.goods.service.operatorcart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.operatorcart.dto.OperatorCartSkuRowDto;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OperatorCartSkuLoadFacadeImplApplyDistributorSkuReplaceTest {

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	@Mock
	private ItemsRelTagsRepository itemsRelTagsRepository;

	@Mock
	private OperatorCartMemberPriceApplicator operatorCartMemberPriceApplicator;

	@Mock
	private ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;

	@InjectMocks
	private OperatorCartSkuLoadFacadeImpl sut;

	@Test
	void standardCartList_storeMatchesShopPoolNotCombinedWithLogistics() {
		OperatorCartSkuRowDto row = new OperatorCartSkuRowDto();
		row.setItemId(10L);
		row.setStore(999);

		DistributorItems di = new DistributorItems();
		di.setItemId(10L);
		di.setStore(7L);
		di.setIsCanSale(true);
		when(distributorItemsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(di));

		Items it = new Items();
		it.setItemId(10L);
		it.setStore(100);
		when(itemsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(it));
		when(itemLogisticsStoreEnricher.resolveLogisticsStore(eq(1L), eq(it))).thenReturn(30);

		var out = sut.applyDistributorSkuReplace(1L, 10004L, "standard", List.of(row));

		assertThat(out).hasSize(1);
		assertThat(out.get(0).getStore()).isEqualTo(7);
		assertThat(out.get(0).getDistributorStore()).isEqualTo(7);
		assertThat(out.get(0).getWarehouseStore()).isEqualTo(100);
		assertThat(out.get(0).getLogisticsStore()).isEqualTo(30);
		verify(itemLogisticsStoreEnricher, never()).combineEffectiveStore(any(Long.class), any(Long.class), anyInt(), anyInt());
	}
}