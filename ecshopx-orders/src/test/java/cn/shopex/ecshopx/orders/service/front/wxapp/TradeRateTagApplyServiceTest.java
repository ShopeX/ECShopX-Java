package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconKeyword;
import cn.shopex.ecshopx.orders.domain.TradeRateTagRel;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconKeywordMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateTagRelMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("评价标签自动归类（ECX-11826）")
class TradeRateTagApplyServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRateLexiconGoods.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexiconKeyword.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateTagRel.class);
	}

	@Test
	void apply_insertsMatchedTag() {
		TradeRateLexiconGoodsMapper goodsMapper = mock(TradeRateLexiconGoodsMapper.class);
		TradeRateLexiconKeywordMapper keywordMapper = mock(TradeRateLexiconKeywordMapper.class);
		TradeRateTagRelMapper tagRelMapper = mock(TradeRateTagRelMapper.class);
		when(goodsMapper.selectList(any())).thenReturn(List.of(bind(9L, 88L)));
		when(tagRelMapper.selectList(any())).thenReturn(List.of());
		when(keywordMapper.selectList(any())).thenReturn(List.of(keyword(9L, "续航")));
		TradeRateTagApplyService service =
				new TradeRateTagApplyService(goodsMapper, keywordMapper, tagRelMapper);

		service.apply(1L, 100L, 88L, "续航很久");

		ArgumentCaptor<TradeRateTagRel> captor = ArgumentCaptor.forClass(TradeRateTagRel.class);
		verify(tagRelMapper).insert(captor.capture());
		assertThat(captor.getValue().getLexiconId()).isEqualTo(9L);
		assertThat(captor.getValue().getRateId()).isEqualTo(100L);
	}

	@Test
	void apply_resubmitOnlyAppendsExisting() {
		TradeRateLexiconGoodsMapper goodsMapper = mock(TradeRateLexiconGoodsMapper.class);
		TradeRateLexiconKeywordMapper keywordMapper = mock(TradeRateLexiconKeywordMapper.class);
		TradeRateTagRelMapper tagRelMapper = mock(TradeRateTagRelMapper.class);
		when(goodsMapper.selectList(any())).thenReturn(List.of(bind(9L, 88L)));
		TradeRateTagRel existing = new TradeRateTagRel();
		existing.setLexiconId(9L);
		when(tagRelMapper.selectList(any())).thenReturn(List.of(existing));
		TradeRateTagApplyService service =
				new TradeRateTagApplyService(goodsMapper, keywordMapper, tagRelMapper);

		service.apply(1L, 100L, 88L, "续航很久");

		verify(tagRelMapper, never()).insert(any(TradeRateTagRel.class));
		verify(tagRelMapper, never()).delete(any());
	}

	private static TradeRateLexiconGoods bind(long lexiconId, long goodsId) {
		TradeRateLexiconGoods row = new TradeRateLexiconGoods();
		row.setCompanyId(1L);
		row.setLexiconId(lexiconId);
		row.setGoodsId(goodsId);
		return row;
	}

	private static TradeRateLexiconKeyword keyword(long lexiconId, String keyword) {
		TradeRateLexiconKeyword row = new TradeRateLexiconKeyword();
		row.setCompanyId(1L);
		row.setLexiconId(lexiconId);
		row.setKeyword(keyword);
		return row;
	}
}
