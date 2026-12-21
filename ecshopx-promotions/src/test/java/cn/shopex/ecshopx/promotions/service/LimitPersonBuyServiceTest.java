package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.promotions.domain.LimitPersonPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.mapper.LimitPersonPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LimitPersonBuyServiceTest {

	@Mock
	private LimitPersonPromotionsMapper limitPersonPromotionsMapper;

	@Mock
	private LimitPromotionsMapper limitPromotionsMapper;

	@InjectMocks
	private LimitPersonBuyService limitPersonBuyService;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), LimitPersonPromotions.class);
	}

	@Test
	void createLimitPerson_whenNoExistingRow_insertsWithActivityWindowWhenDayZero() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(null);
		LimitPromotions limit = new LimitPromotions();
		limit.setLimitId(10L);
		limit.setStartTime(now - 100);
		limit.setEndTime(now + 1000);
		when(limitPromotionsMapper.selectById(10L)).thenReturn(limit);

		limitPersonBuyService.createLimitPerson(
				Map.of(
						"limit_id",
						10L,
						"user_id",
						1172L,
						"item_id",
						7670L,
						"company_id",
						141L,
						"number",
						2L,
						"day",
						0,
						"distributor_id",
						0L));

		ArgumentCaptor<LimitPersonPromotions> captor = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).insert(captor.capture());
		LimitPersonPromotions inserted = captor.getValue();
		assertThat(inserted.getLimitId()).isEqualTo(10L);
		assertThat(inserted.getUserId()).isEqualTo(1172L);
		assertThat(inserted.getItemId()).isEqualTo(7670L);
		assertThat(inserted.getCompanyId()).isEqualTo(141L);
		assertThat(inserted.getNumber()).isEqualTo(2L);
		assertThat(inserted.getStartTime()).isEqualTo(now - 100);
		assertThat(inserted.getEndTime()).isEqualTo(now + 1000);
		verify(limitPersonPromotionsMapper, never()).update(any(), any());
	}

	@Test
	void createLimitPerson_whenExistingRow_accumulatesNumber() {
		LimitPersonPromotions existing = new LimitPersonPromotions();
		existing.setId(99L);
		existing.setNumber(3L);
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

		limitPersonBuyService.createLimitPerson(
				Map.of(
						"limit_id",
						10L,
						"user_id",
						1172L,
						"item_id",
						7670L,
						"company_id",
						141L,
						"number",
						2L,
						"day",
						0,
						"distributor_id",
						0L));

		verify(limitPersonPromotionsMapper, never()).insert(any(LimitPersonPromotions.class));
		ArgumentCaptor<LimitPersonPromotions> updateCaptor = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).updateById(updateCaptor.capture());
		assertThat(updateCaptor.getValue().getNumber()).isEqualTo(5L);
		assertThat(updateCaptor.getValue().getId()).isEqualTo(99L);
	}

	@Test
	void getLimitPersonBuyNumber_sumsActiveActivityRows() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		LimitPersonPromotions row = new LimitPersonPromotions();
		row.setLimitId(10L);
		row.setNumber(4L);
		when(limitPersonPromotionsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(row));
		LimitPromotions limit = new LimitPromotions();
		limit.setStartTime(now - 10);
		limit.setEndTime(now + 1000);
		when(limitPromotionsMapper.selectById(10L)).thenReturn(limit);

		long bought = limitPersonBuyService.getLimitPersonBuyNumber(141L, 1172L, 7670L);

		assertThat(bought).isEqualTo(4L);
	}

	@Test
	void getLimitPersonBuyNumber_returnsZeroWhenNoRows() {
		when(limitPersonPromotionsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

		assertThat(limitPersonBuyService.getLimitPersonBuyNumber(141L, 1172L, 7670L)).isZero();
	}

	@Test
	void reserveForOrder_usesDayWindowFromRuleJsonWhenDayPositive() {
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(null);
		LimitPromotions limit = new LimitPromotions();
		limit.setLimitId(10L);
		limit.setRule("{\"day\":3,\"limit\":2}");
		when(limitPromotionsMapper.selectById(10L)).thenReturn(limit);
		when(limitPersonPromotionsMapper.insert(any(LimitPersonPromotions.class))).thenReturn(1);

		limitPersonBuyService.reserveForOrder(141L, 1172L, 9001L, 10L, 7670L, 0L, 2);

		ArgumentCaptor<LimitPersonPromotions> captor = ArgumentCaptor.forClass(LimitPersonPromotions.class);
		verify(limitPersonPromotionsMapper).insert(captor.capture());
		LimitPersonPromotions inserted = captor.getValue();
		assertThat(inserted.getEndTime() - inserted.getStartTime()).isEqualTo(3 * 24 * 3600);
	}

	@Test
	void reserveForOrder_throwsWhenLimitActivityMissing() {
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(null);
		when(limitPromotionsMapper.selectById(10L)).thenReturn(null);

		assertThatThrownBy(() -> limitPersonBuyService.reserveForOrder(141L, 1172L, 9001L, 10L, 7670L, 0L, 2))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("限购活动不存在");
	}

	@Test
	void getLimitPersonBuyNumber_countsReservedAndConfirmed_skipsReleased_includesLegacyBlank() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		LimitPersonPromotions reserved = row(now, 10L, 2L, "RESERVED");
		LimitPersonPromotions confirmed = row(now, 10L, 3L, "CONFIRMED");
		LimitPersonPromotions released = row(now, 10L, 9L, "RELEASED");
		LimitPersonPromotions legacy = row(now, 10L, 4L, null);
		when(limitPersonPromotionsMapper.selectList(any(LambdaQueryWrapper.class)))
				.thenReturn(List.of(reserved, confirmed, released, legacy));
		LimitPromotions limit = new LimitPromotions();
		limit.setStartTime(now - 10);
		limit.setEndTime(now + 1000);
		when(limitPromotionsMapper.selectById(10L)).thenReturn(limit);

		long bought = limitPersonBuyService.getLimitPersonBuyNumber(141L, 1172L, 7670L);

		assertThat(bought).isEqualTo(9L);
	}

	@Test
	void releaseForOrder_usesConditionalUpdateOnCurrentNumberAndStatus() {
		LimitPersonPromotions existing = reservedRow(7L, 3L);
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(existing);
		when(limitPersonPromotionsMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(1);

		limitPersonBuyService.releaseForOrder(141L, 1172L, 9001L, 10L, 7670L, 0L, 1);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<LimitPersonPromotions>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(limitPersonPromotionsMapper).update(eq(null), cap.capture());
		verify(limitPersonPromotionsMapper, never()).updateById(any(LimitPersonPromotions.class));
		String where = String.valueOf(cap.getValue().getSqlSegment());
		assertThat(where).contains("number");
		assertThat(where).contains("reserve_status");
		assertThat(cap.getValue().getParamNameValuePairs().values()).contains(3L);
		assertThat(cap.getValue().getSqlSet()).contains("number");
	}

	@Test
	void releaseForOrder_whenConcurrentRetryAlreadySubtracted_doesNotSubtractAgain() {
		LimitPersonPromotions first = reservedRow(7L, 3L);
		LimitPersonPromotions afterWinner = reservedRow(7L, 2L);
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(first, afterWinner);
		when(limitPersonPromotionsMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(0);

		limitPersonBuyService.releaseForOrder(141L, 1172L, 9001L, 10L, 7670L, 0L, 1);

		verify(limitPersonPromotionsMapper, org.mockito.Mockito.times(1))
				.update(eq(null), any(LambdaUpdateWrapper.class));
		verify(limitPersonPromotionsMapper, never()).updateById(any(LimitPersonPromotions.class));
	}

	@Test
	void releaseForOrder_leftoverRetryAfterPartialReleaseKeepsRemainingQuota() {
		LimitPersonPromotions remaining = reservedRow(7L, 2L);
		when(limitPersonPromotionsMapper.selectOne(any(Wrapper.class))).thenReturn(remaining);
		when(limitPersonPromotionsMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(1);

		limitPersonBuyService.releaseForOrder(141L, 1172L, 9001L, 10L, 7670L, 0L, 1);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<LimitPersonPromotions>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(limitPersonPromotionsMapper).update(eq(null), cap.capture());
		assertThat(cap.getValue().getParamNameValuePairs().values()).contains(1L);
		assertThat(cap.getValue().getParamNameValuePairs().values()).doesNotContain(0L);
	}

	private static LimitPersonPromotions reservedRow(long id, long number) {
		LimitPersonPromotions row = new LimitPersonPromotions();
		row.setId(id);
		row.setNumber(number);
		row.setReserveStatus("RESERVED");
		row.setCompanyId(141L);
		row.setOrderId(9001L);
		row.setLimitId(10L);
		row.setItemId(7670L);
		row.setDistributorId(0L);
		return row;
	}

	private static LimitPersonPromotions row(int now, long limitId, long number, String reserveStatus) {
		LimitPersonPromotions row = new LimitPersonPromotions();
		row.setLimitId(limitId);
		row.setNumber(number);
		row.setReserveStatus(reserveStatus);
		row.setStartTime(now - 1);
		row.setEndTime(now + 3600);
		return row;
	}
}
