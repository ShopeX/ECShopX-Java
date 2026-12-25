package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconKeyword;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconType;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconKeywordMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@DisplayName("评价词库管理端维护（ECX-11828）")
class TradeRateLexiconAdminServiceTest {

	private static final long COMPANY_ID = 1L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRateLexicon.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexiconGoods.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexiconKeyword.class);
	}

	@Test
	void create_forbiddenRejectsGoodsAndKeywords() {
		TradeRateLexiconAdminService service = service(mocks());
		Map<String, Object> body = body(TradeRateLexiconType.FORBIDDEN, "保证治愈");
		body.put("goods_ids", List.of(501));
		assertThatThrownBy(() -> service.create(COMPANY_ID, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("禁用词或敏感词不能关联产品或关键词");
	}

	@Test
	void create_duplicateNameSameTypeRejected() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectCount(any())).thenReturn(1L);
		TradeRateLexiconAdminService service = service(m);
		assertThatThrownBy(() -> service.create(COMPANY_ID, body(TradeRateLexiconType.TAG, "质地轻薄")))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("词条名称已存在");
	}

	@Test
	void create_tagPersistsGoodsAndKeywords() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectCount(any())).thenReturn(0L);
		when(m.lexiconMapper.countGoodsByCompany(COMPANY_ID, 501L)).thenReturn(1L);
		when(m.lexiconMapper.insert(any(TradeRateLexicon.class)))
				.thenAnswer(
						inv -> {
							TradeRateLexicon row = inv.getArgument(0);
							row.setLexiconId(9L);
							return 1;
						});
		when(m.lexiconMapper.selectOne(any())).thenReturn(saved(9L, TradeRateLexiconType.TAG, "质地轻薄"));
		when(m.goodsMapper.selectList(any())).thenReturn(List.of(goods(9L, 501L)));
		when(m.keywordMapper.selectList(any())).thenReturn(List.of(keyword(9L, "轻薄")));
		when(m.lexiconMapper.selectGoodsName(COMPANY_ID, 501L)).thenReturn("清透防晒乳");

		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> body = body(TradeRateLexiconType.TAG, "质地轻薄");
		body.put("goods_ids", List.of(501));
		body.put("keywords", List.of("轻薄"));
		Map<String, Object> row = service.create(COMPANY_ID, body);

		assertThat(row.get("lexicon_id")).isEqualTo(9L);
		assertThat(row.get("word_type")).isEqualTo(TradeRateLexiconType.TAG);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> goods = (List<Map<String, Object>>) row.get("goods");
		assertThat(goods).hasSize(1);
		assertThat(goods.get(0).get("goods_id")).isEqualTo(501L);
		assertThat(goods.get(0).get("item_name")).isEqualTo("清透防晒乳");
		assertThat(row.get("keywords")).isEqualTo(List.of("轻薄"));
		verify(m.goodsMapper).insert(any(TradeRateLexiconGoods.class));
		verify(m.keywordMapper).insert(any(TradeRateLexiconKeyword.class));
	}

	@Test
	void create_missingGoodsRejected() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectCount(any())).thenReturn(0L);
		when(m.lexiconMapper.countGoodsByCompany(COMPANY_ID, 999L)).thenReturn(0L);
		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> body = body(TradeRateLexiconType.TAG, "质地轻薄");
		body.put("goods_ids", List.of(999));
		assertThatThrownBy(() -> service.create(COMPANY_ID, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("关联产品不存在");
	}

	@Test
	void update_cannotChangeType() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectOne(any())).thenReturn(saved(9L, TradeRateLexiconType.TAG, "质地轻薄"));
		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> body = body(TradeRateLexiconType.FORBIDDEN, "质地轻薄");
		assertThatThrownBy(() -> service.update(COMPANY_ID, 9L, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("词条类型不可修改");
	}

	@Test
	void delete_missingRejected() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectOne(any())).thenReturn(null);
		TradeRateLexiconAdminService service = service(m);
		assertThatThrownBy(() -> service.delete(COMPANY_ID, 9L))
				.isInstanceOf(ResourceException.class)
				.hasMessage("词条不存在");
	}

	@Test
	void delete_removesLexiconGoodsKeywordsOnly() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectOne(any())).thenReturn(saved(9L, TradeRateLexiconType.TAG, "质地轻薄"));
		when(m.lexiconMapper.delete(any())).thenReturn(1);
		TradeRateLexiconAdminService service = service(m);
		service.delete(COMPANY_ID, 9L);
		verify(m.goodsMapper).delete(any());
		verify(m.keywordMapper).delete(any());
		verify(m.lexiconMapper).delete(any());
	}

	@Test
	void create_normalizedDuplicateKeywordsRejected() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectCount(any())).thenReturn(0L);
		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> body = body(TradeRateLexiconType.TAG, "质地轻薄");
		body.put("keywords", List.of("Light", "ＬＩＧＨＴ"));
		assertThatThrownBy(() -> service.create(COMPANY_ID, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("关键词重复");
		verify(m.lexiconMapper, never()).insert(any(TradeRateLexicon.class));
	}

	@Test
	void list_invalidTypeRejected() {
		TradeRateLexiconAdminService service = service(mocks());
		assertThatThrownBy(() -> service.list(COMPANY_ID, null, "UNKNOWN", 1, 20))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("词条类型无效");
	}

	@Test
	void list_returnsTagRow() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectPage(any(Page.class), any()))
				.thenAnswer(
						inv -> {
							Page<TradeRateLexicon> page = inv.getArgument(0);
							page.setRecords(List.of(saved(9L, TradeRateLexiconType.TAG, "质地轻薄")));
							page.setTotal(1);
							return page;
						});
		when(m.goodsMapper.selectList(any())).thenReturn(List.of(goods(9L, 501L)));
		when(m.keywordMapper.selectList(any())).thenReturn(List.of(keyword(9L, "轻薄")));
		when(m.lexiconMapper.selectGoodsName(COMPANY_ID, 501L)).thenReturn("清透防晒乳");
		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> data = service.list(COMPANY_ID, "轻薄", TradeRateLexiconType.TAG, 1, 20);
		assertThat(data.get("total_count")).isEqualTo(1L);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
		assertThat(list).hasSize(1);
		assertThat(list.get(0).get("word_name")).isEqualTo("质地轻薄");
		assertThat(list.get(0).get("keywords")).isEqualTo(List.of("轻薄"));
	}

	@Test
	void detail_missingRejected() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectOne(any())).thenReturn(null);
		TradeRateLexiconAdminService service = service(m);
		assertThatThrownBy(() -> service.detail(COMPANY_ID, 9L))
				.isInstanceOf(ResourceException.class)
				.hasMessage("词条不存在");
	}

	@Test
	void update_replacesGoodsAndKeywords() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectOne(any())).thenReturn(saved(9L, TradeRateLexiconType.TAG, "质地轻薄"));
		when(m.lexiconMapper.selectCount(any())).thenReturn(0L);
		when(m.lexiconMapper.countGoodsByCompany(COMPANY_ID, 502L)).thenReturn(1L);
		when(m.lexiconMapper.updateById(any(TradeRateLexicon.class))).thenReturn(1);
		when(m.goodsMapper.selectList(any())).thenReturn(List.of(goods(9L, 502L)));
		when(m.keywordMapper.selectList(any())).thenReturn(List.of(keyword(9L, "超轻")));
		when(m.lexiconMapper.selectGoodsName(COMPANY_ID, 502L)).thenReturn("轻薄防晒乳");
		TradeRateLexiconAdminService service = service(m);
		Map<String, Object> body = body(TradeRateLexiconType.TAG, "质地轻薄");
		body.put("goods_ids", List.of(502));
		body.put("keywords", List.of("超轻"));
		Map<String, Object> row = service.update(COMPANY_ID, 9L, body);
		assertThat(row.get("keywords")).isEqualTo(List.of("超轻"));
		verify(m.goodsMapper).delete(any());
		verify(m.keywordMapper).delete(any());
		verify(m.goodsMapper).insert(any(TradeRateLexiconGoods.class));
		verify(m.keywordMapper).insert(any(TradeRateLexiconKeyword.class));
	}

	@Test
	void create_blankNameRejected() {
		TradeRateLexiconAdminService service = service(mocks());
		assertThatThrownBy(() -> service.create(COMPANY_ID, body(TradeRateLexiconType.TAG, "  ")))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("词条名称不能为空");
	}

	@Test
	void create_trimsName() {
		Mocks m = mocks();
		when(m.lexiconMapper.selectCount(any())).thenReturn(0L);
		when(m.lexiconMapper.insert(any(TradeRateLexicon.class)))
				.thenAnswer(
						inv -> {
							TradeRateLexicon row = inv.getArgument(0);
							row.setLexiconId(3L);
							return 1;
						});
		when(m.lexiconMapper.selectOne(any()))
				.thenReturn(saved(3L, TradeRateLexiconType.SENSITIVE, "私下转账"));
		when(m.goodsMapper.selectList(any())).thenReturn(List.of());
		when(m.keywordMapper.selectList(any())).thenReturn(List.of());
		TradeRateLexiconAdminService service = service(m);
		service.create(COMPANY_ID, body(TradeRateLexiconType.SENSITIVE, "  私下转账  "));
		ArgumentCaptor<TradeRateLexicon> captor = ArgumentCaptor.forClass(TradeRateLexicon.class);
		verify(m.lexiconMapper).insert(captor.capture());
		assertThat(captor.getValue().getWordName()).isEqualTo("私下转账");
		verify(m.lexiconMapper, never()).countGoodsByCompany(anyLong(), anyLong());
	}

	private static TradeRateLexiconAdminService service(Mocks m) {
		return new TradeRateLexiconAdminService(
				m.lexiconMapper, m.goodsMapper, m.keywordMapper);
	}

	private static Mocks mocks() {
		return new Mocks(
				mock(TradeRateLexiconMapper.class),
				mock(TradeRateLexiconGoodsMapper.class),
				mock(TradeRateLexiconKeywordMapper.class));
	}

	private static Map<String, Object> body(String type, String name) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("word_type", type);
		m.put("word_name", name);
		return m;
	}

	private static TradeRateLexicon saved(long id, String type, String name) {
		TradeRateLexicon row = new TradeRateLexicon();
		row.setLexiconId(id);
		row.setCompanyId(COMPANY_ID);
		row.setWordType(type);
		row.setWordName(name);
		row.setRemark("");
		row.setCreated(1);
		row.setUpdated(1);
		return row;
	}

	private static TradeRateLexiconGoods goods(long lexiconId, long goodsId) {
		TradeRateLexiconGoods g = new TradeRateLexiconGoods();
		g.setLexiconId(lexiconId);
		g.setCompanyId(COMPANY_ID);
		g.setGoodsId(goodsId);
		return g;
	}

	private static TradeRateLexiconKeyword keyword(long lexiconId, String keyword) {
		TradeRateLexiconKeyword k = new TradeRateLexiconKeyword();
		k.setLexiconId(lexiconId);
		k.setCompanyId(COMPANY_ID);
		k.setKeyword(keyword);
		return k;
	}

	private record Mocks(
			TradeRateLexiconMapper lexiconMapper,
			TradeRateLexiconGoodsMapper goodsMapper,
			TradeRateLexiconKeywordMapper keywordMapper) {}
}
