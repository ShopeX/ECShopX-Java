package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.companys.service.setting.CompanysPharmaIndustrySettingReadService;
import cn.shopex.ecshopx.goods.dispatch.ItemBatchEditStatusEventJobEnqueuePort;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsListQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsMedicineRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsItemsBatchApproveStatusServiceSearchIndexHookTest {

	@Mock
	private GoodsItemsBatchStatusQueryParamsService goodsItemsBatchStatusQueryParamsService;
	@Mock
	private ItemsListQueryRepository itemsListQueryRepository;
	@Mock
	private ItemsRepository itemsRepository;
	@Mock
	private ItemsMedicineRepository itemsMedicineRepository;
	@Mock
	private SupplierItemsRepository supplierItemsRepository;
	@Mock
	private CompanysPharmaIndustrySettingReadService companysPharmaIndustrySettingReadService;
	@Mock
	private ItemBatchEditStatusEventJobEnqueuePort itemBatchEditStatusEventJobEnqueuePort;
	@Mock
	private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	private GoodsItemsBatchApproveStatusService service;

	@BeforeEach
	void setUp() {
		service =
				new GoodsItemsBatchApproveStatusService(
						goodsItemsBatchStatusQueryParamsService,
						itemsListQueryRepository,
						itemsRepository,
						itemsMedicineRepository,
						supplierItemsRepository,
						companysPharmaIndustrySettingReadService,
						itemBatchEditStatusEventJobEnqueuePort,
						goodsSearchIndexDirtyFanout,
						new ObjectMapper());
	}

	@Test
	void updateItemsStatusForOpenapi_fansOutSearchIndexAfterApproveStatusChange() {
		Items sku = new Items();
		sku.setItemId(10621L);
		sku.setDefaultItemId(10621L);
		sku.setGoodsId(10621L);
		when(itemsRepository.listByCompanyIdAndGoodsId(38L, 10621L, false)).thenReturn(List.of(sku));

		service.updateItemsStatusForOpenapi(38L, List.of(Map.of("goods_id", 10621L)), "instock");

		verify(itemsRepository).updateApproveStatusByCompanyAndGoodsId(38L, 10621L, "instock");
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 10621L);
		verify(itemBatchEditStatusEventJobEnqueuePort)
				.enqueueAfterApproveStatusUpdate(eq(38L), eq(10621L), eq("instock"));
	}
}