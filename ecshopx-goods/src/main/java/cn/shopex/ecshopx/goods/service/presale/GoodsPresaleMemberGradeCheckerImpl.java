package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserVipGradeGetService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 会员等级校验实现（ECX-10797）：用户当前 vip_grade_id / grade_id 任一命中配置即通过。
 *
 * <p>⚠️ R2 口径验证点：契约 grade_ids 取自 membercard_grade；双体系并集匹配为过渡口径，
 * 待产品确认后收敛（矩阵 §6 记录）。
 */
@Service
public class GoodsPresaleMemberGradeCheckerImpl implements GoodsPresaleMemberGradeChecker {

	private static final Set<String> GRADE_KEYS = Set.of("vip_grade_id", "grade_id");

	private final VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService;

	public GoodsPresaleMemberGradeCheckerImpl(VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService) {
		this.vipGradeUserVipGradeGetService = vipGradeUserVipGradeGetService;
	}

	@Override
	public boolean userInGrades(long companyId, long userId, List<Long> gradeIds) {
		if (gradeIds == null || gradeIds.isEmpty()) {
			return false;
		}
		Map<String, Object> userGrade = vipGradeUserVipGradeGetService.userVipGradeGet(companyId, userId, false);
		if (userGrade == null) {
			return false;
		}
		Set<Long> allowed = new HashSet<>(gradeIds);
		for (String key : GRADE_KEYS) {
			Object value = userGrade.get(key);
			Long gradeId = toLong(value);
			if (gradeId != null && allowed.contains(gradeId)) {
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
