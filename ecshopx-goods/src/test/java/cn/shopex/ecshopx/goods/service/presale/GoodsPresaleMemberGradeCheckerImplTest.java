package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserVipGradeGetService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11313：grade_ids 以 membercard_grade / members.grade_id 为主。 */
@ExtendWith(MockitoExtension.class)
class GoodsPresaleMemberGradeCheckerImplTest {

	private static final long COMPANY_ID = 1001L;
	private static final long USER_ID = 9L;

	@Mock VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService;

	@Mock MemberAccountService memberAccountService;

	private GoodsPresaleMemberGradeCheckerImpl checker;

	@BeforeEach
	void setUp() {
		checker = new GoodsPresaleMemberGradeCheckerImpl(vipGradeUserVipGradeGetService, memberAccountService);
	}

	/** 黑钻等 loyalty 等级：只匹配 members.grade_id，不依赖付费卡 vip_grade_id。 */
	@Test
	void matchesWhenMembersGradeIdInConfiguredList() {
		when(memberAccountService.getMemberInfo(USER_ID, COMPANY_ID)).thenReturn(Map.of("grade_id", 101L));

		assertThat(checker.userInGrades(COMPANY_ID, USER_ID, List.of(101L, 103L))).isTrue();
	}

	@Test
	void rejectsWhenMembersGradeIdNotInList() {
		when(memberAccountService.getMemberInfo(USER_ID, COMPANY_ID)).thenReturn(Map.of("grade_id", 99L));
		when(vipGradeUserVipGradeGetService.userVipGradeGet(COMPANY_ID, USER_ID, false)).thenReturn(Map.of());

		assertThat(checker.userInGrades(COMPANY_ID, USER_ID, List.of(101L))).isFalse();
	}

	/** 付费卡：vip_grade_id 仍可作为并集命中（R2 过渡口径）。 */
	@Test
	void matchesWhenVipGradeIdInConfiguredList() {
		when(memberAccountService.getMemberInfo(USER_ID, COMPANY_ID)).thenReturn(Map.of("grade_id", 1L));
		when(vipGradeUserVipGradeGetService.userVipGradeGet(COMPANY_ID, USER_ID, false))
				.thenReturn(Map.of("vip_grade_id", 501L));

		assertThat(checker.userInGrades(COMPANY_ID, USER_ID, List.of(501L))).isTrue();
	}

	@Test
	void rejectsWhenGradeIdsEmpty() {
		assertThat(checker.userInGrades(COMPANY_ID, USER_ID, List.of())).isFalse();
	}
}
