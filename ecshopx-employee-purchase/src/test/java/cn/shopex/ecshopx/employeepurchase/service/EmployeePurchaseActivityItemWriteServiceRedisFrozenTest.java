package cn.shopex.ecshopx.employeepurchase.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.employeepurchase.domain.Activities;
import cn.shopex.ecshopx.employeepurchase.domain.ActivityItems;
import cn.shopex.ecshopx.employeepurchase.mapper.ActivitiesMapper;
import cn.shopex.ecshopx.employeepurchase.mapper.ActivityItemsMapper;
import cn.shopex.ecshopx.employeepurchase.mapper.EmployeePurchaseActivityItemInsertMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeePurchaseActivityItemWriteServiceRedisFrozenTest {

	@Mock private ActivitiesMapper activitiesMapper;
	@Mock private ItemsMapper itemsMapper;
	@Mock private EmployeePurchaseActivityItemInsertMapper employeePurchaseActivityItemInsertMapper;
	@Mock private EmployeePurchaseActivityItemsCategoryRedisService employeePurchaseActivityItemsCategoryRedisService;
	@Mock private EmployeePurchasePresaleItemGuard employeePurchasePresaleItemGuard;
	@Mock private EmployeePurchaseActivityItemStoreRedisService employeePurchaseActivityItemStoreRedisService;
	@Mock private ActivityItemsMapper activityItemsMapper;

	private EmployeePurchaseActivityItemWriteService service;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), Activities.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), Items.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), ActivityItems.class);
	}

	@BeforeEach
	void setUp() {
		service =
				new EmployeePurchaseActivityItemWriteService(
						activitiesMapper,
						itemsMapper,
						employeePurchaseActivityItemInsertMapper,
						employeePurchaseActivityItemsCategoryRedisService,
						employeePurchasePresaleItemGuard,
						employeePurchaseActivityItemStoreRedisService,
						activityItemsMapper);
	}

	@Test
	void repeatSave_existingSpec_doesNotOverwriteRedisWithBookOnly() {
		Activities activity = new Activities();
		activity.setId(77L);
		activity.setCompanyId(11L);
		activity.setIfShareStore(false);
		when(activitiesMapper.selectOne(any())).thenReturn(activity);

		Items item = new Items();
		item.setItemId(101L);
		item.setGoodsId(201L);
		item.setPrice(100);
		item.setStore(50);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item));
		when(employeePurchasePresaleItemGuard.withoutActivePresale(eq(11L), any())).thenAnswer(inv -> inv.getArgument(1));

		ActivityItems existing = new ActivityItems();
		existing.setItemId(101L);
		existing.setActivityStore(10);
		existing.setActivityStoreFrozen(5);
		when(activityItemsMapper.selectList(any())).thenReturn(List.of(existing));

		service.writeOneBatch(77L, 11L, List.of(101L), 0L, null);

		verify(employeePurchaseActivityItemStoreRedisService, never())
				.syncAvailable(eq(11L), eq(77L), eq(101L), org.mockito.ArgumentMatchers.anyInt(), eq(0));
	}
}