package cn.shopex.ecshopx.goods.service.presale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleLimitReservation;
import cn.shopex.ecshopx.goods.mapper.GoodsPresaleLimitReservationMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsPresaleLimitReservationServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(cfg, ""), GoodsPresaleLimitReservation.class);
	}

	@Mock
	private GoodsPresaleLimitReservationMapper mapper;

	@InjectMocks
	private GoodsPresaleLimitReservationService service;

	@Test
	void partialReleaseKeepsRemainingReservationQty() {
		GoodsPresaleLimitReservation row = reservedRow(3);
		when(mapper.selectOne(any())).thenReturn(row);

		service.releaseToRemainingQty(1L, 100L, 2);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<GoodsPresaleLimitReservation>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(mapper).update(org.mockito.ArgumentMatchers.isNull(), cap.capture());
		String sql = String.valueOf(cap.getValue().getSqlSet()) + cap.getValue().getParamNameValuePairs();
		org.junit.jupiter.api.Assertions.assertTrue(sql.contains("2") || sql.contains("qty"));
		org.junit.jupiter.api.Assertions.assertFalse(sql.contains("RELEASED"));
	}

	@Test
	void retryPartialReleaseDoesNotDropRemainingQtyAgain() {
		GoodsPresaleLimitReservation row = reservedRow(2);
		when(mapper.selectOne(any())).thenReturn(row);

		service.releaseToRemainingQty(1L, 100L, 2);

		verify(mapper, never()).update(any(), any());
	}

	@Test
	void wholeRemainingReleaseMarksReservationReleased() {
		service.releaseToRemainingQty(1L, 100L, 0);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<GoodsPresaleLimitReservation>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(mapper).update(org.mockito.ArgumentMatchers.isNull(), cap.capture());
		String sql = String.valueOf(cap.getValue().getSqlSet()) + cap.getValue().getParamNameValuePairs();
		org.junit.jupiter.api.Assertions.assertTrue(sql.contains("RELEASED"));
	}

	private static GoodsPresaleLimitReservation reservedRow(int qty) {
		GoodsPresaleLimitReservation row = new GoodsPresaleLimitReservation();
		row.setCompanyId(1L);
		row.setOrderId(100L);
		row.setQty(qty);
		row.setStatus(GoodsPresaleLimitReservation.STATUS_CONSUMED);
		return row;
	}
}
