package cn.shopex.ecshopx.goods.service.faq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaq;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaqRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqRelGoodsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsFaqFrontServiceTest {

	@Mock
	private GoodsFaqMapper faqMapper;

	@Mock
	private GoodsFaqRelGoodsMapper relGoodsMapper;

	@Mock
	private ItemsMapper itemsMapper;

	private GoodsFaqFrontService service;

	@BeforeAll
	static void initMybatisMeta() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, GoodsFaq.class);
		TableInfoHelper.initTableInfo(assistant, GoodsFaqRelGoods.class);
		TableInfoHelper.initTableInfo(assistant, Items.class);
	}

	@BeforeEach
	void setUp() {
		service = new GoodsFaqFrontService(faqMapper, relGoodsMapper, itemsMapper);
	}

	@Test
	void listForFront_returnsOnlyPublishedRelatedInFaqIdsOrder() {
		// faq_ids 顺序 1003,1001,1002；1002 已下架(status=2)不会被 faqMapper 返回
		when(relGoodsMapper.selectList(any()))
				.thenReturn(List.of(rel(1003L), rel(1001L), rel(1002L)));
		when(faqMapper.selectList(any()))
				.thenReturn(
						List.of(
								faq(1001L, "问题1", "回答1", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1003L, "问题3", "回答3", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(1003L, 1001L, 1002L));

		assertEquals(50L, out.get("goods_id"));
		assertEquals(2, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(1003L, list.get(0).get("id"));
		assertEquals(1001L, list.get(1).get("id"));
	}

	@Test
	void listForFront_emptyFaqIdsReturnsEmptyWithoutQuery() {
		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of());

		assertEquals(0, out.get("total"));
		assertEquals(List.of(), out.get("list"));
		verify(relGoodsMapper, never()).selectList(any());
		verify(faqMapper, never()).selectList(any());
	}

	@Test
	void listForFront_newRelatedButNotSelectedIsNotShown() {
		// 关联池有 1008，但组件只勾选 1001 → 只查/返回 1001（1008 不在 cleanFaqIds 内）
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1001L)));
		when(faqMapper.selectList(any()))
				.thenReturn(List.of(faq(1001L, "问题1", "回答1", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(1001L));

		assertEquals(1, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(1001L, list.get(0).get("id"));
	}

	@Test
	void listForFront_unrelatedFaqIdFilteredOut() {
		when(relGoodsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(9999L));

		assertEquals(0, out.get("total"));
		verify(faqMapper, never()).selectList(any());
	}

	@Test
	void listForFront_resolvesGoodsIdFromItemId() {
		Items item = new Items();
		item.setItemId(501L);
		item.setGoodsId(50L);
		item.setCompanyId(1L);
		when(itemsMapper.selectOne(any())).thenReturn(item);
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1001L)));
		when(faqMapper.selectList(any()))
				.thenReturn(List.of(faq(1001L, "问题1", "回答1", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, null, 501L, List.of(1001L));

		assertEquals(50L, out.get("goods_id"));
		assertEquals(1, out.get("total"));
	}

	@Test
	void listForFront_deduplicatesFaqIds() {
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1001L)));
		when(faqMapper.selectList(any()))
				.thenReturn(List.of(faq(1001L, "问题1", "回答1", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(1001L, 1001L));

		assertEquals(1, out.get("total"));
	}

	@Test
	void listForFront_rejectsMissingGoodsAndItem() {
		assertThrows(BadRequestException.class, () -> service.listForFront(1L, null, null, List.of(1L)));
	}

	@Test
	void listForFront_rejectsUnknownItemId() {
		when(itemsMapper.selectOne(any())).thenReturn(null);
		assertThrows(BadRequestException.class, () -> service.listForFront(1L, null, 999L, List.of(1L)));
	}

	private static GoodsFaq faq(long id, String q, String a, int status) {
		GoodsFaq faq = new GoodsFaq();
		faq.setId(id);
		faq.setCompanyId(1L);
		faq.setQuestion(q);
		faq.setAnswer(a);
		faq.setStatus(status);
		faq.setCreated(1700000000);
		faq.setUpdated(1700000000);
		return faq;
	}

	private static GoodsFaqRelGoods rel(long faqId) {
		GoodsFaqRelGoods rel = new GoodsFaqRelGoods();
		rel.setCompanyId(1L);
		rel.setFaqId(faqId);
		rel.setGoodsId(50L);
		rel.setCreated(1700000000);
		return rel;
	}
}
