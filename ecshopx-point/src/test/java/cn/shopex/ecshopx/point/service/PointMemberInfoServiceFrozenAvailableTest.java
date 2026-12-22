package cn.shopex.ecshopx.point.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.shuyun.ShuyunOpenPlatformPointPort;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.point.domain.PointMember;
import cn.shopex.ecshopx.point.mapper.PointMemberMapper;
import cn.shopex.ecshopx.point.service.shuyun.ShuyunMemberPointSyncPort;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmMemberCurrentIntegralPort;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmSettingReadPort;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PointMemberInfoServiceFrozenAvailableTest {

	@Mock private PointMemberMapper pointMemberMapper;
	@Mock private ShuyunMemberPointSyncPort shuyunMemberPointSyncPort;
	@Mock private DmCrmSettingReadPort dmCrmSettingReadPort;
	@Mock private MemberAccountService memberAccountService;
	@Mock private DmCrmMemberCurrentIntegralPort dmCrmMemberCurrentIntegralPort;
	@Mock private ShuyunOpenPlatformPointPort openPlatformPointPort;

	private PointMemberInfoService service;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), PointMember.class);
	}

	@BeforeEach
	void setUp() {
		service =
				new PointMemberInfoService(
						false,
						shuyunMemberPointSyncPort,
						new PointMemberBalanceReadService(pointMemberMapper),
						dmCrmSettingReadPort,
						memberAccountService,
						dmCrmMemberCurrentIntegralPort,
						openPlatformPointPort);
	}

	@Test
	void localPointInfoReturnsAvailableBalanceMinusFrozenAndFrozenField() {
		when(openPlatformPointPort.isOpenPlatformPointEnabled(38L)).thenReturn(false);
		when(dmCrmSettingReadPort.isPointIntegrationOpen(38L)).thenReturn(false);
		when(pointMemberMapper.selectOne(any())).thenReturn(member(26988L, 100L));

		Map<String, Object> data = service.info(38L, 278L);

		assertEquals(38L, data.get("company_id"));
		assertEquals(278L, data.get("user_id"));
		assertEquals(26888L, data.get("point"));
		assertEquals(100L, data.get("frozen_point"));
	}

	@Test
	void localPointInfoFloorsAvailableAtZeroWhenFrozenExceedsBalance() {
		when(openPlatformPointPort.isOpenPlatformPointEnabled(38L)).thenReturn(false);
		when(dmCrmSettingReadPort.isPointIntegrationOpen(38L)).thenReturn(false);
		when(pointMemberMapper.selectOne(any())).thenReturn(member(20L, 50L));

		Map<String, Object> data = service.info(38L, 278L);

		assertEquals(0L, data.get("point"));
		assertEquals(50L, data.get("frozen_point"));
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
