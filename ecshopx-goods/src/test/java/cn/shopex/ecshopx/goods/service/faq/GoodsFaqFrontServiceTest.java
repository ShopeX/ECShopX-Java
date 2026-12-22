package cn.shopex.ecshopx.goods.service.faq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
	void listForFront_goodsIdAndFaqIds_prioritizesFaqIdsAndAppendsRemainingByIdDesc() {
		// 商品 50 关联 1001,1003,1005,1008；组件传入排序 faq_ids=[1003,1001]
		// 预期：1003, 1001 置顶按传参顺序；多出来的 1008, 1005 按 id 倒序排在后面
		when(relGoodsMapper.selectList(any()))
				.thenReturn(List.of(rel(1001L), rel(1003L), rel(1005L), rel(1008L)));
		when(faqMapper.selectList(any()))
				.thenReturn(
						List.of(
								faq(1001L, "Q1", "A1", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1003L, "Q3", "A3", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1005L, "Q5", "A5", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1008L, "Q8", "A8", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(1003L, 1001L));

		assertEquals(50L, out.get("goods_id"));
		assertEquals(4, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(List.of(1003L, 1001L, 1008L, 1005L), list.stream().map(r -> r.get("id")).toList());
	}

	@Test
	void listForFront_goodsIdWithEmptyFaqIds_returnsAllRelatedPublishedByIdDesc() {
		when(relGoodsMapper.selectList(any())).thenReturn(List.of(rel(1001L), rel(1005L)));
		when(faqMapper.selectList(any()))
				.thenReturn(
						List.of(
								faq(1001L, "Q1", "A1", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1005L, "Q5", "A5", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of());

		assertEquals(50L, out.get("goods_id"));
		assertEquals(2, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(List.of(1005L, 1001L), list.stream().map(r -> r.get("id")).toList());
	}

	@Test
	void listForFront_onlyFaqIds_returnsMatchedInFaqIdsOrder() {
		when(faqMapper.selectList(any()))
				.thenReturn(
						List.of(
								faq(1001L, "Q1", "A1", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1003L, "Q3", "A3", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, null, null, List.of(1003L, 1001L, 9999L));

		assertNull(out.get("goods_id"));
		assertEquals(2, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(List.of(1003L, 1001L), list.stream().map(r -> r.get("id")).toList());
		verify(relGoodsMapper, never()).selectList(any());
	}

	@Test
	void listForFront_neitherGoodsIdNorFaqIds_returnsCompanyPublishedByIdDesc() {
		when(faqMapper.selectList(any()))
				.thenReturn(
						List.of(
								faq(1002L, "Q2", "A2", GoodsFaqAdminService.STATUS_PUBLISHED),
								faq(1009L, "Q9", "A9", GoodsFaqAdminService.STATUS_PUBLISHED)));

		Map<String, Object> out = service.listForFront(1L, null, null, List.of());

		assertNull(out.get("goods_id"));
		assertEquals(2, out.get("total"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) out.get("list");
		assertEquals(List.of(1009L, 1002L), list.stream().map(r -> r.get("id")).toList());
		verify(relGoodsMapper, never()).selectList(any());
	}

	@Test
	void listForFront_goodsWithNoRelations_returnsEmptyWithoutQueryingFaqTable() {
		when(relGoodsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> out = service.listForFront(1L, 50L, null, List.of(1001L));

		assertEquals(50L, out.get("goods_id"));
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
	void listForFront_rejectsNonPositiveGoodsIdOrFaqIds() {
		assertThrows(BadRequestException.class, () -> service.listForFront(1L, 0L, null, List.of()));
		assertThrows(BadRequestException.class, () -> service.listForFront(1L, null, 0L, List.of()));
		assertThrows(BadRequestException.class, () -> service.listForFront(1L, 50L, null, List.of(0L)));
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
