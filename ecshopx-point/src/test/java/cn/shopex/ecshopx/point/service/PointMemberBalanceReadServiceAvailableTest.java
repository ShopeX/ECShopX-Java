package cn.shopex.ecshopx.point.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.point.domain.PointMember;
import cn.shopex.ecshopx.point.mapper.PointMemberMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PointMemberBalanceReadServiceAvailableTest {

	@Mock private PointMemberMapper pointMemberMapper;

	private PointMemberBalanceReadService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), PointMember.class);
	}

	@BeforeEach
	void setUp() {
		service = new PointMemberBalanceReadService(pointMemberMapper);
	}

	@Test
	void availablePointIsBookMinusFrozen() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(26988L, 100L));

		assertEquals(26988L, service.getPointBalance(38L, 278L));
		assertEquals(100L, service.getFrozenPoint(38L, 278L));
		assertEquals(26888L, service.getAvailablePoint(38L, 278L));
	}

	@Test
	void availablePointFloorsAtZeroWhenFrozenExceedsBook() {
		when(pointMemberMapper.selectOne(any())).thenReturn(member(20L, 50L));

		assertEquals(0L, service.getAvailablePoint(38L, 278L));
	}

	private static PointMember member(long point, long frozen) {
		PointMember row = new PointMember();
		row.setCompanyId(38L);
		row.setUserId(278L);
		row.setPoint(point);
		row.setFrozenPoint(frozen);
		return row;
	}
}
