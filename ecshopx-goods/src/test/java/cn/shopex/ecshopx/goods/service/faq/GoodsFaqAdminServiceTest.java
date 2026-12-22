package cn.shopex.ecshopx.goods.service.faq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaq;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaqRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqRelGoodsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsFaqAdminServiceTest {

	@BeforeAll
	static void initMybatisMeta() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, GoodsFaq.class);
		TableInfoHelper.initTableInfo(assistant, GoodsFaqRelGoods.class);
		TableInfoHelper.initTableInfo(assistant, Items.class);
	}

	@Mock
	private GoodsFaqMapper faqMapper;

	@Mock
	private GoodsFaqRelGoodsMapper relGoodsMapper;

	@Mock
	private ItemsMapper itemsMapper;

	private GoodsFaqAdminService service;

	@BeforeEach
	void setUp() {
		service = new GoodsFaqAdminService(faqMapper, relGoodsMapper, itemsMapper);
	}

	@Test
	void create_defaultsToUnpublished_andDeduplicatesGoodsIds() {
		when(itemsMapper.selectList(any()))
				.thenReturn(List.of(item(101L, 1001L, "咖啡机", true), item(102L, 1002L, "保温杯", true)));
		doAnswer(
						inv -> {
							GoodsFaq faq = inv.getArgument(0);
							faq.setId(501L);
							return 1;
						})
				.when(faqMapper)
				.insert(any(GoodsFaq.class));

		Map<String, Object> out =
				service.create(1L, "  这款咖啡机可以用咖啡粉吗?  ", "  可以，使用随附的咖啡粉滤杯即可。  ", List.of(1001L, 1002L, 1001L));

		assertEquals(501L, out.get("id"));
		assertEquals("这款咖啡机可以用咖啡粉吗?", out.get("question"));
		assertEquals("可以，使用随附的咖啡粉滤杯即可。", out.get("answer"));
		assertEquals(GoodsFaqAdminService.STATUS_UNPUBLISHED, out.get("status"));
		assertEquals(2L, out.get("goods_count"));
		assertEquals(List.of(1001L, 1002L), out.get("goods_ids"));

		ArgumentCaptor<GoodsFaqRelGoods> relCaptor = ArgumentCaptor.forClass(GoodsFaqRelGoods.class);
		verify(relGoodsMapper, times(2)).insert(relCaptor.capture());
		List<Long> savedGoodsIds =
				relCaptor.getAllValues().stream().map(GoodsFaqRelGoods::getGoodsId).toList();
		assertEquals(List.of(1001L, 1002L), savedGoodsIds);
	}

	@Test
	void create_rejectsMissingGoodsIdsInCompany() {
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(101L, 1001L, "咖啡机", true)));

		BadRequestException ex =
				assertThrows(
						BadRequestException.class,
						() -> service.create(1L, "问题", "回答", List.of(1001L, 9999L)));
		assertTrue(ex.getMessage().contains("9999"));
		verify(faqMapper, never()).insert(any(GoodsFaq.class));
	}

	@Test
	void list_aggregatesGoodsCountsAndReturnsRows() {
		GoodsFaq faq1 = faq(1001L, 1L, "问题1", "回答1", GoodsFaqAdminService.STATUS_PUBLISHED);
		GoodsFaq faq2 = faq(1002L, 1L, "问题2", "回答2", GoodsFaqAdminService.STATUS_UNPUBLISHED);
		Page<GoodsFaq> page = new Page<>(1, 10, 2);
		page.setRecords(List.of(faq1, faq2));
		when(faqMapper.selectPage(any(), any())).thenReturn(page);

		when(relGoodsMapper.selectList(any()))
				.thenReturn(
						List.of(
								rel(1001L, 11L),
								rel(1001L, 12L),
								rel(1001L, 13L),
								rel(1002L, 21L)));

		Map<String, Object> out = service.list(1L, null, null, null, null, 1, 10);

		assertEquals(2L, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(2, list.size());
		assertEquals(3L, list.get(0).get("goods_count"));
		assertEquals(1L, list.get(1).get("goods_count"));
	}

	@Test
	void list_shortCircuitsWhenGoodsFilterMatchesNoFaq() {
		when(relGoodsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> out = service.list(1L, null, null, 888L, null, 1, 10);

		assertEquals(0L, out.get("total"));
		assertEquals(List.of(), out.get("list"));
		verify(faqMapper, never()).selectPage(any(), any());
	}

	@Test
	void list_rejectsInvalidStatusFilter() {
		assertThrows(BadRequestException.class, () -> service.list(1L, null, null, null, 9, 1, 10));
	}

	@Test
	void list_supportsOnlyFaqIdsWithoutQueryingRelTable() {
		GoodsFaq faq1 = faq(1003L, 1L, "Q3", "A3", GoodsFaqAdminService.STATUS_PUBLISHED);
		Page<GoodsFaq> page = new Page<>(1, 10, 1);
		page.setRecords(List.of(faq1));
		when(faqMapper.selectPage(any(), any())).thenReturn(page);
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1003L, 50L)));

		Map<String, Object> out = service.list(1L, null, null, null, List.of(1003L, 1001L), null, 1, 10);

		assertEquals(1L, out.get("total"));
		assertEquals(
				"ORDER BY CASE id WHEN 1003 THEN 0 WHEN 1001 THEN 1 ELSE 2 END ASC, id DESC",
				GoodsFaqAdminService.buildPriorityOrderBySql(List.of(1003L, 1001L)));
	}

	@Test
	void list_rejectsNonPositiveFaqIds() {
		assertThrows(
				BadRequestException.class,
				() -> service.list(1L, null, null, null, List.of(0L), null, 1, 10));
	}

	@Test
	void detail_returnsGoodsListPreferringDefaultSku() {
		GoodsFaq existing = faq(1001L, 1L, "问题", "回答", GoodsFaqAdminService.STATUS_PUBLISHED);
		when(faqMapper.selectOne(any())).thenReturn(existing);
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1001L, 50L), rel(1001L, 60L)));
		when(itemsMapper.selectList(any()))
				.thenReturn(
						List.of(
								item(501L, 50L, "意式咖啡机", true),
								item(502L, 50L, "意式咖啡机-黑色", false)));

		Map<String, Object> out = service.detail(1L, 1001L);

		assertEquals(List.of(50L, 60L), out.get("goods_ids"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> goodsList = (List<Map<String, Object>>) out.get("goods_list");
		assertEquals(2, goodsList.size());
		assertEquals(50L, goodsList.get(0).get("goods_id"));
		assertEquals(501L, goodsList.get(0).get("item_id"));
		assertEquals("意式咖啡机", goodsList.get(0).get("item_name"));
		assertEquals(60L, goodsList.get(1).get("goods_id"));
		assertNull(goodsList.get(1).get("item_id"));
	}

	@Test
	void listGoods_returnsPaginatedGoodsRows() {
		GoodsFaq existing = faq(1001L, 1L, "问题", "回答", GoodsFaqAdminService.STATUS_PUBLISHED);
		when(faqMapper.selectOne(any())).thenReturn(existing);
		Page<GoodsFaqRelGoods> relPage = new Page<>(1, 20, 1);
		relPage.setRecords(List.of(rel(1001L, 50L)));
		when(relGoodsMapper.selectPage(any(), any())).thenReturn(relPage);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(501L, 50L, "护眼台灯", true)));

		Map<String, Object> out = service.listGoods(1L, 1001L, 1, 20);

		assertEquals(1L, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> rows = (List<Map<String, Object>>) out.get("list");
		assertEquals(1, rows.size());
		assertEquals(50L, rows.get(0).get("goods_id"));
		assertEquals("护眼台灯", rows.get(0).get("item_name"));
	}

	@Test
	void update_keepsOriginalStatus_andReplacesRelGoods() {
		GoodsFaq existing = faq(1001L, 1L, "旧问题", "旧回答", GoodsFaqAdminService.STATUS_PUBLISHED);
		when(faqMapper.selectOne(any())).thenReturn(existing);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item(201L, 2001L, "跑鞋", true)));

		Map<String, Object> out = service.update(1L, 1001L, "新问题", "新回答", List.of(2001L));

		assertEquals(GoodsFaqAdminService.STATUS_PUBLISHED, out.get("status"));
		assertEquals("新问题", out.get("question"));
		assertEquals("新回答", out.get("answer"));
		assertEquals(List.of(2001L), out.get("goods_ids"));
		verify(faqMapper).updateById(existing);
		verify(relGoodsMapper).delete(any());
		verify(relGoodsMapper).insert(any(GoodsFaqRelGoods.class));
	}

	@Test
	void updateStatus_enforcesValidTransitions() {
		GoodsFaq unpublished = faq(1L, 1L, "Q", "A", GoodsFaqAdminService.STATUS_UNPUBLISHED);
		when(faqMapper.selectOne(any())).thenReturn(unpublished);

		assertThrows(
				BadRequestException.class,
				() -> service.updateStatus(1L, 1L, GoodsFaqAdminService.STATUS_OFFLINE));
		assertThrows(
				BadRequestException.class,
				() -> service.updateStatus(1L, 1L, GoodsFaqAdminService.STATUS_UNPUBLISHED));

		Map<String, Object> publishedOut =
				service.updateStatus(1L, 1L, GoodsFaqAdminService.STATUS_PUBLISHED);
		assertEquals(GoodsFaqAdminService.STATUS_PUBLISHED, publishedOut.get("status"));

		Map<String, Object> offlineOut =
				service.updateStatus(1L, 1L, GoodsFaqAdminService.STATUS_OFFLINE);
		assertEquals(GoodsFaqAdminService.STATUS_OFFLINE, offlineOut.get("status"));

		Map<String, Object> republishOut =
				service.updateStatus(1L, 1L, GoodsFaqAdminService.STATUS_PUBLISHED);
		assertEquals(GoodsFaqAdminService.STATUS_PUBLISHED, republishOut.get("status"));
	}

	@Test
	void delete_hardDeletesRelationsAndFaq() {
		GoodsFaq existing = faq(1001L, 1L, "Q", "A", GoodsFaqAdminService.STATUS_UNPUBLISHED);
		when(faqMapper.selectOne(any())).thenReturn(existing);

		Map<String, Object> out = service.delete(1L, 1001L);

		assertEquals(1001L, out.get("id"));
		verify(relGoodsMapper).delete(any());
		verify(faqMapper).delete(any());
	}

	@Test
	void detail_throwsResourceExceptionWhenNotFound() {
		when(faqMapper.selectOne(any())).thenReturn(null);
		assertThrows(ResourceException.class, () -> service.detail(1L, 999L));
	}

	private static GoodsFaq faq(long id, long companyId, String q, String a, int status) {
		GoodsFaq faq = new GoodsFaq();
		faq.setId(id);
		faq.setCompanyId(companyId);
		faq.setQuestion(q);
		faq.setAnswer(a);
		faq.setStatus(status);
		faq.setCreated(1700000000);
		faq.setUpdated(1700000000);
		return faq;
	}

	private static GoodsFaqRelGoods rel(long faqId, long goodsId) {
		GoodsFaqRelGoods rel = new GoodsFaqRelGoods();
		rel.setCompanyId(1L);
		rel.setFaqId(faqId);
		rel.setGoodsId(goodsId);
		rel.setCreated(1700000000);
		return rel;
	}

	private static Items item(long itemId, long goodsId, String name, boolean isDefault) {
		Items item = new Items();
		item.setItemId(itemId);
		item.setGoodsId(goodsId);
		item.setCompanyId(1L);
		item.setItemName(name);
		item.setItemBn("BN-" + itemId);
		item.setGoodsBn("GBN-" + goodsId);
		item.setPics("[]");
		item.setPrice(9900);
		item.setApproveStatus("onsale");
		item.setIsDefault(isDefault);
		return item;
	}
}
