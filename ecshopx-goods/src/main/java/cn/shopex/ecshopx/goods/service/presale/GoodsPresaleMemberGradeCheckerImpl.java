package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserVipGradeGetService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 会员等级校验实现（ECX-10797 / ECX-11313）：优先匹配 {@code members.grade_id}
 *（membercard_grade），付费卡 {@code vip_grade_id} 作为并集过渡口径（R2）。
 */
@Service
public class GoodsPresaleMemberGradeCheckerImpl implements GoodsPresaleMemberGradeChecker {

	private final VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService;
	private final MemberAccountService memberAccountService;

	public GoodsPresaleMemberGradeCheckerImpl(
			VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService,
			MemberAccountService memberAccountService) {
		this.vipGradeUserVipGradeGetService = vipGradeUserVipGradeGetService;
		this.memberAccountService = memberAccountService;
	}

	@Override
	public boolean userInGrades(long companyId, long userId, List<Long> gradeIds) {
		if (gradeIds == null || gradeIds.isEmpty()) {
			return false;
		}
		Set<Long> allowed = new HashSet<>(gradeIds);

		Map<String, Object> member = memberAccountService.getMemberInfo(userId, companyId);
		Long memberGradeId = toLong(member == null ? null : member.get("grade_id"));
		if (memberGradeId != null && allowed.contains(memberGradeId)) {
			return true;
		}

		Map<String, Object> userGrade = vipGradeUserVipGradeGetService.userVipGradeGet(companyId, userId, false);
		if (userGrade != null) {
			Long vipGradeId = toLong(userGrade.get("vip_grade_id"));
			if (vipGradeId != null && allowed.contains(vipGradeId)) {
				return true;
			}
			// 兼容旧实现曾读到的 grade_id（付费卡 map 偶发带出）
			Long vipSideGradeId = toLong(userGrade.get("grade_id"));
			if (vipSideGradeId != null && allowed.contains(vipSideGradeId)) {
				return true;
			}
		}
		return false;
	}

	private static Long toLong(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number n) {
			return n.longValue();
		}
		try {
			String s = String.valueOf(value).trim();
			return s.isEmpty() ? null : Long.valueOf(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
