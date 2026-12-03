/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员直属下级行（PromoterChildrenListService:182-241）。
 * 基础 21 键 + 佣金统计 9 键（defaultBrokerageStats 缺省 0 + 按 user_id 批量统计覆盖；
 * 统计源 promoterStatisticsRowToMap 11 键中 rechargePoint/cashWithdrawalPoint 可被覆盖追加）
 * + 条件 identity_name（OEM）= **30 键基础，上限 32**。类型证据 Promoter 域。
 * 内存分页（全量 SELECT 后 subList）；created DESC。
 */
@Schema(name = "PopularizePromoterChildRow", description = "直属下级行（30 键基础，OEM/统计覆盖上限 32）")
public class PopularizePromoterChildRowDoc {

	@Schema(description = "关系深度（**恒 1**，直属下级）", example = "1")
	public Integer relationship_depth;

	@Schema(description = "推广员 ID（=id）", example = "2")
	public Long promoter_id;

	@Schema(description = "推广员 ID", example = "2")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID（可 null）", example = "2")
	public Long user_id;

	@Schema(description = "上级推广员 ID（=请求 promoter_id）", example = "1")
	public Long pid;

	@Schema(description = "等级（可 null）", example = "1")
	public Integer grade_level;

	@Schema(description = "店铺状态（缺省 0）", example = "0")
	public Integer shop_status;

	@Schema(description = "是否推广员（1）", example = "1")
	public Integer is_promoter;

	@Schema(description = "是否禁用（可 null）", example = "0")
	public Integer disabled;

	@Schema(description = "是否购买（可 null）", example = "0")
	public Integer is_buy;

	@Schema(description = "绑定时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "上级手机号（null → 空串；DataPass 属性真值且非空白 → maskMobile：前3+******+第10位起）", example = "")
	public String pmobile;

	@Schema(description = "直属下级数（countDirectChildrenByPidList；查无 0）", example = "0")
	public Long children_count;

	@Schema(description = "绑定日期（yyyy-MM-dd Asia/Shanghai；created null → 空串）", example = "2023-11-15")
	public String bind_date;

	@Schema(description = "会员手机号（摘要查无/uid≤0 → 空串；DataPass 属性真值且非空白 → maskMobile：前3+******+第10位起）", example = "13800138000")
	public String mobile;

	@Schema(description = "会员用户名（查无空串；DataPass 属性真值 → maskTruename：除末位字符外逐字符打 *，单字符不变）", example = "user2")
	public String username;

	@Schema(description = "微信昵称（查无空串；DataPass 属性真值 → maskTruename：除末位字符外逐字符打 *，单字符不变）", example = "")
	public String nickname;

	@Schema(description = "微信头像（查无空串）", example = "")
	public String headimgurl;

	@Schema(description = "等级显示名（readPromoterGradeDisplayName）", example = "一级推广员")
	public String promoter_grade_name;

	@Schema(description = "等级开关（**字符串 \"true\"/\"false\"**）", example = "false")
	public String is_open_promoter_grade;

	@Schema(description = "订单商品总额（分；统计缺省 0）", example = "0")
	public Long itemTotalPrice;

	@Schema(description = "佣金总额（分）", example = "0")
	public Long rebateTotal;

	@Schema(description = "未结算佣金（分）", example = "0")
	public Long noCloseRebate;

	@Schema(description = "已提现佣金（分）", example = "0")
	public Long cashWithdrawalRebate;

	@Schema(description = "提现冻结佣金（分）", example = "0")
	public Long freezeCashWithdrawalRebate;

	@Schema(description = "充值返利佣金（分）", example = "0")
	public Long rechargeRebate;

	@Schema(description = "已支付佣金（分）", example = "0")
	public Long payedRebate;

	@Schema(description = "未结算积分", example = "0")
	public Long noClosePoint;

	@Schema(description = "积分总额", example = "0")
	public Long pointTotal;

	@Schema(description = "【条件键：OEM 数云且 identity_id>0 且查有】推广员身份名", example = "")
	public String identity_name;

	@Schema(description = "【条件键：统计行非缺省】充值积分（统计行覆盖时出现；Long）", example = "0")
	public Long rechargePoint;

	@Schema(description = "【条件键：统计行非缺省】已提现积分（统计行覆盖时出现；Long）", example = "0")
	public Long cashWithdrawalPoint;

}
