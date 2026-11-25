package cn.shopex.ecshopx.goods.service.presale;

import java.util.List;

/** 预售特定会员等级校验端口（ECX-10797 / F-103 / ECX-11313；members.grade_id 优先，vip_grade_id 并集）。 */
public interface GoodsPresaleMemberGradeChecker {

	/**
	 * 判断用户是否命中配置的会员等级列表。
	 *
	 * @param gradeIds 配置的可购买会员等级 ID（grade_ids JSON 解析结果）
	 */
	boolean userInGrades(long companyId, long userId, List<Long> gradeIds);
}
