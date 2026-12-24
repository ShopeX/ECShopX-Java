package cn.shopex.ecshopx.goods.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.domain.ItemsTags;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.ItemsRelTagsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsListFilter;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/** 标签关联商品分页：计数口径 items_rel_tags，行按关联顺序，缺失商品占位。 */
@ExtendWith(MockitoExtension.class)
class ItemsTagsQueryServiceTagItemsTest {

	@Mock
	private ItemsTagsRepository itemsTagsRepository;

	@Mock
	private ItemsRelTagsRepository itemsRelTagsRepository;

	@Mock
	private ItemsTagsMultiLangApplier itemsTagsMultiLangApplier;

	@Mock
	private DistributorMapper distributorMapper;

	@Mock
	private ItemsMapper itemsMapper;

	private ItemsTagsQueryService service;

	@BeforeAll
	static void initMybatisTableInfo() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new Configuration(), "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, ItemsRelTags.class);
	}

	@BeforeEach
	void setUp() {
		service =
				new ItemsTagsQueryService(
						itemsTagsRepository, itemsRelTagsRepository, itemsTagsMultiLangApplier, distributorMapper, itemsMapper);
	}

	private static ItemsTags tag(long tagId, Long companyId, String tagName) {
		ItemsTags entity = new ItemsTags();
		entity.setTagId(tagId);
		entity.setCompanyId(companyId);
		entity.setTagName(tagName);
		return entity;
	}

	private static ItemsRelTags rel(long id, long itemId) {
		ItemsRelTags row = new ItemsRelTags();
		row.setId(id);
		row.setItemId(itemId);
		return row;
	}

	private static Items item(long itemId, long goodsId, String name) {
		Items it = new Items();
		it.setItemId(itemId);
		it.setGoodsId(goodsId);
		it.setItemName(name);
		it.setPics("[\"https://example.com/1.jpg\"]");
		it.setPrice(19900);
		it.setApproveStatus("onsale");
		return it;
	}

	@Test
	void foreignCompany_throwsTagNotFound() {
		when(itemsTagsRepository.selectById(7L)).thenReturn(tag(7L, 99L, "他司标签"));

		assertThatThrownBy(() -> service.getTagItems(11L, 7L, 1, 10))
				.isInstanceOf(ResourceException.class)
				.hasMessage("标签不存在");
	}

	@Test
	void missingTag_throwsTagNotFound() {
		when(itemsTagsRepository.selectById(7L)).thenReturn(null);

		assertThatThrownBy(() -> service.getTagItems(11L, 7L, 1, 10))
				.isInstanceOf(ResourceException.class)
				.hasMessage("标签不存在");
	}

	@Test
	@SuppressWarnings("unchecked")
	void returnsPagedItemsInRelOrder_withPlaceholderForMissing() {
		when(itemsTagsRepository.selectById(7L)).thenReturn(tag(7L, 11L, "New"));
		IPage<ItemsRelTags> relPage = new Page<>(1, 10, 2L);
		relPage.setRecords(List.of(rel(1L, 101L), rel(2L, 102L)));
		when(itemsRelTagsRepository.pageByCompanyIdAndTagId(11L, 7L, 1, 10)).thenReturn(relPage);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(101L, 55L, "示例商品")));

		Map<String, Object> out = service.getTagItems(11L, 7L, 1, 10);

		assertThat(out.get("tag_id")).isEqualTo(7L);
		assertThat(out.get("tag_name")).isEqualTo("New");
		assertThat(out.get("total_count")).isEqualTo(2L);
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertThat(list).hasSize(2);
		assertThat(list.get(0).get("item_id")).isEqualTo(101L);
		assertThat(list.get(0).get("goods_id")).isEqualTo(55L);
		assertThat(list.get(0).get("item_name")).isEqualTo("示例商品");
		assertThat(list.get(0).get("pics")).isEqualTo(List.of("https://example.com/1.jpg"));
		assertThat(list.get(0).get("price")).isEqualTo(19900);
		assertThat(list.get(1).get("item_id")).isEqualTo(102L);
		assertThat(list.get(1).get("item_name")).isNull();
		assertThat(list.get(1).get("pics")).isEqualTo(List.of());
	}

	@Test
	void noRelations_returnsEmptyList() {
		when(itemsTagsRepository.selectById(7L)).thenReturn(tag(7L, 11L, "New"));
		IPage<ItemsRelTags> relPage = new Page<>(1, 10, 0L);
		relPage.setRecords(List.of());
		when(itemsRelTagsRepository.pageByCompanyIdAndTagId(11L, 7L, 1, 10)).thenReturn(relPage);

		Map<String, Object> out = service.getTagItems(11L, 7L, 1, 10);

		assertThat(out.get("total_count")).isEqualTo(0L);
		assertThat(out.get("list")).isEqualTo(List.of());
	}

	@Test
	@SuppressWarnings("unchecked")
	void tagsList_returnsGoodsCountPerTag() {
		Page<ItemsTags> pageRes = new Page<>(1, 10, 2L);
		pageRes.setRecords(List.of(tag(1L, 11L, "New"), tag(2L, 11L, "Best")));
		when(itemsTagsRepository.selectPageByFilter(any(Page.class), any(ItemsTagsListFilter.class))).thenReturn(pageRes);
		when(itemsRelTagsRepository.countGoodsByCompanyIdAndTagIds(11L, Set.of(1L, 2L)))
				.thenReturn(Map.of(1L, 12L));

		Map<String, Object> out = service.getTagsList(11L, 0L, 1, 10, null, false, null, "zh-CN", "all", false, null);

		assertThat(out.get("total_count")).isEqualTo(2L);
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertThat(list).hasSize(2);
		assertThat(list.get(0).get("tag_id")).isEqualTo(1L);
		assertThat(list.get(0).get("goods_count")).isEqualTo(12L);
		assertThat(list.get(1).get("tag_id")).isEqualTo(2L);
		assertThat(list.get(1).get("goods_count")).isEqualTo(0L);
	}

	@Test
	void tagsList_filterByGoodsIds_resolvesDefaultItemIdsAndIntersectsKeyword() {
		Items g55 = new Items();
		g55.setGoodsId(55L);
		g55.setItemId(101L);
		g55.setDefaultItemId(101L);
		Items g56 = new Items();
		g56.setGoodsId(56L);
		g56.setItemId(202L);
		g56.setDefaultItemId(202L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(g55, g56));
		when(itemsRelTagsRepository.listTagIdsByCompanyIdAndItemIds(11L, List.of(101L, 202L)))
				.thenReturn(List.of(1L, 2L, 3L));
		when(itemsTagsRepository.selectTagIdsByKeywordForCompany(11L, "New", "zh-CN"))
				.thenReturn(List.of(2L, 9L));

		Page<ItemsTags> pageRes = new Page<>(1, 10, 1L);
		pageRes.setRecords(List.of(tag(2L, 11L, "New")));
		ArgumentCaptor<ItemsTagsListFilter> filterCaptor = ArgumentCaptor.forClass(ItemsTagsListFilter.class);
		when(itemsTagsRepository.selectPageByFilter(any(Page.class), filterCaptor.capture())).thenReturn(pageRes);
		when(itemsRelTagsRepository.countGoodsByCompanyIdAndTagIds(11L, Set.of(2L))).thenReturn(Map.of(2L, 5L));

		Map<String, Object> out =
				service.getTagsList(11L, 0L, 1, 10, "New", false, null, "zh-CN", "all", false, null, List.of(55L, 56L));

		assertThat(filterCaptor.getValue().getTagIdsIn()).containsExactly(2L);
		assertThat(out.get("total_count")).isEqualTo(1L);
	}

	@Test
	void tagsList_filterByGoodsIds_noMatchedTagsReturnsEmptyImmediately() {
		Items g55 = new Items();
		g55.setGoodsId(55L);
		g55.setItemId(101L);
		g55.setDefaultItemId(101L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(g55));
		when(itemsRelTagsRepository.listTagIdsByCompanyIdAndItemIds(11L, List.of(101L))).thenReturn(List.of());

		Map<String, Object> out =
				service.getTagsList(11L, 0L, 1, 10, null, false, null, "zh-CN", "all", false, null, List.of(55L));

		assertThat(out.get("total_count")).isEqualTo(0L);
		assertThat(out.get("list")).isEqualTo(List.of());
		verify(itemsTagsRepository, never()).selectPageByFilter(any(), any());
	}

	@Test
	@SuppressWarnings("unchecked")
	void migrateItemId_deletesDuplicateTagRowAndUpdatesRemaining() {
		ItemsRelTagsMapper rawMapper = Mockito.mock(ItemsRelTagsMapper.class);
		ItemsRelTagsRepository realRepo = new ItemsRelTagsRepository(rawMapper);

		ItemsRelTags oldDup = new ItemsRelTags();
		oldDup.setId(10L);
		oldDup.setTagId(1L);
		oldDup.setItemId(100L);
		ItemsRelTags oldKeep = new ItemsRelTags();
		oldKeep.setId(11L);
		oldKeep.setTagId(2L);
		oldKeep.setItemId(100L);

		ItemsRelTags newExisting = new ItemsRelTags();
		newExisting.setId(20L);
		newExisting.setTagId(1L);
		newExisting.setItemId(200L);

		when(rawMapper.selectList(any())).thenReturn(List.of(oldDup, oldKeep), List.of(newExisting));

		realRepo.migrateItemId(11L, 100L, 200L);

		verify(rawMapper).deleteByIds(eq(List.of(10L)));
		verify(rawMapper).update(eq(null), any());
	}
}
