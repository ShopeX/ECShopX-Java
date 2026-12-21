package cn.shopex.ecshopx.pointsmall.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.pointsmall.domain.PointsmallItems;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PointsmallItemsBatchStoreUpdateFrozenGuardTest {

	@Mock private PointsmallItemsMapper pointsmallItemsMapper;
	@Mock private PointsmallItemStoreRedisWriteService pointsmallItemStoreRedisWriteService;

	private PointsmallItemsBatchStoreUpdateService service;

	@BeforeEach
	void setUp() {
		service =
				new PointsmallItemsBatchStoreUpdateService(
						pointsmallItemsMapper, pointsmallItemStoreRedisWriteService, new ObjectMapper());
	}

	@Test
	void updateFromMerged_belowFrozen_rejectsBeforePersist() {
		PointsmallItems entity = new PointsmallItems();
		entity.setItemId(5L);
		entity.setStore(12);
		entity.setStoreFrozen(10);
		when(pointsmallItemsMapper.selectById(5L)).thenReturn(entity);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", 5L);
		row.put("store", 8);
		Map<String, Object> merged = Map.of("items", List.of(row));

		assertThrows(ResourceException.class, () -> service.updateFromMerged(1L, merged));
		verify(pointsmallItemsMapper, never()).updateById(org.mockito.ArgumentMatchers.<PointsmallItems>any());
		verify(pointsmallItemStoreRedisWriteService, never()).save(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyInt());
	}
}