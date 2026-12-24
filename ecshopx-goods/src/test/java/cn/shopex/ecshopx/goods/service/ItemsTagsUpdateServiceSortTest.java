package cn.shopex.ecshopx.goods.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.ItemsTags;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 标签行内改排序：sort 越大越靠前；不存在/他公司/他店校验与编辑标签一致。 */
@ExtendWith(MockitoExtension.class)
class ItemsTagsUpdateServiceSortTest {

	@Mock
	private ItemsTagsRepository repository;

	@Mock
	private ItemsTagsMultiLangApplier itemsTagsMultiLangApplier;

	private ItemsTagsUpdateService service;

	@BeforeEach
	void setUp() {
		service = new ItemsTagsUpdateService(repository, itemsTagsMultiLangApplier);
	}

	private static ItemsTags tag(long tagId, Long companyId, Long distributorId) {
		ItemsTags entity = new ItemsTags();
		entity.setTagId(tagId);
		entity.setCompanyId(companyId);
		entity.setDistributorId(distributorId);
		entity.setSort(0);
		return entity;
	}

	@Test
	void updateSort_setsSortAndReturnsTagIdAndSort() {
		ItemsTags existing = tag(7L, 11L, 0L);
		when(repository.selectById(7L)).thenReturn(existing);

		Map<String, Object> out = service.updateSort(11L, 0L, 7L, 10);

		assertThat(existing.getSort()).isEqualTo(10);
		assertThat(out).containsEntry("tag_id", 7L).containsEntry("sort", 10);
		verify(repository).update(existing);
	}

	@Test
	void updateSort_nullSortFallsBackToZero() {
		ItemsTags existing = tag(7L, 11L, 0L);
		existing.setSort(5);
		when(repository.selectById(7L)).thenReturn(existing);

		Map<String, Object> out = service.updateSort(11L, 0L, 7L, null);

		assertThat(out).containsEntry("sort", 0);
	}

	@Test
	void updateSort_missingTag_throws() {
		when(repository.selectById(7L)).thenReturn(null);

		assertThatThrownBy(() -> service.updateSort(11L, 0L, 7L, 10))
				.isInstanceOf(ResourceException.class)
				.hasMessage("标签不存在");
	}

	@Test
	void updateSort_foreignCompany_throws() {
		when(repository.selectById(7L)).thenReturn(tag(7L, 99L, 0L));

		assertThatThrownBy(() -> service.updateSort(11L, 0L, 7L, 10))
				.isInstanceOf(ResourceException.class)
				.hasMessage("未查询到更新数据");
	}

	@Test
	void updateSort_otherDistributor_throws() {
		when(repository.selectById(7L)).thenReturn(tag(7L, 11L, 3L));

		assertThatThrownBy(() -> service.updateSort(11L, 5L, 7L, 10))
				.isInstanceOf(ResourceException.class)
				.hasMessage("没有权限编辑该标签");
	}

	@Test
	void rowMap_includesSortWithZeroFallback() {
		ItemsTags entity = tag(7L, 11L, 0L);
		entity.setSort(null);

		assertThat(ItemsTagsRowMaps.toTagRowMap(entity)).containsEntry("sort", 0);

		entity.setSort(3);
		assertThat(ItemsTagsRowMaps.toTagRowMap(entity)).containsEntry("sort", 3);
	}
}
