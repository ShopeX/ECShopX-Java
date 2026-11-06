package cn.shopex.ecshopx.goods.service.presale;

import java.util.List;

/** 预售特定会员等级校验端口（ECX-10797 / F-103；R2 口径：membercard_grade / vip_grade 并集匹配）。 */
public interface GoodsPresaleMemberGradeChecker {

	/**
	 * 判断用户是否命中配置的会员等级列表。
	 *
	 * @param gradeIds 配置的可购买会员等级 ID（grade_ids JSON 解析结果）
	 */
	boolean userInGrades(long companyId, long userId, List<Long> gradeIds);
}
