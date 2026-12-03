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
 * 仅 OpenAPI 文档；推广员一级身份行（PromoterFirstIdentityListService:114-145，**恒 26 键**）。
 * 类型证据 Promoter 域 + MemberAccountService 摘要 + PromoterIdentity.name。
 * DB 分页（MP selectPage）：company_id + is_subordinates=1 + is_promoter=1 + disabled=0，无显式排序。
 */
@Schema(name = "PopularizePromoterFirstIdentityRow", description = "一级身份推广员行（恒 26 键）")
public class PopularizePromoterFirstIdentityRowDoc {

	@Schema(description = "推广员 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID（可 null）", example = "2")
	public Long user_id;

	@Schema(description = "推广员身份 ID（缺省 0）", example = "0")
	public Long identity_id;

	@Schema(description = "是否可发展下级分销员（本列表恒 1，过滤条件）", example = "1")
	public Integer is_subordinates;

	@Schema(description = "上级推广员 ID（可 null）", example = "1")
	public Long pid;

	@Schema(description = "上级手机号（null → 空串）", example = "")
	public String pmobile;

	@Schema(description = "上级推广员名称（null → 空串）", example = "")
	public String pname;

	@Schema(description = "自定义店铺名称（null → 空串）", example = "")
	public String shop_name;

	@Schema(description = "提现支付宝姓名（null → 空串）", example = "")
	public String alipay_name;

	@Schema(description = "推广店铺描述（null → 空串）", example = "")
	public String brief;

	@Schema(description = "推广店铺封面（null → 空串）", example = "")
	public String shop_pic;

	@Schema(description = "提现支付宝账号（null → 空串）", example = "")
	public String alipay_account;

	@Schema(description = "推广员等级（可 null）", example = "1")
	public Integer grade_level;

	@Schema(description = "是否推广员（本列表恒 1，过滤条件）", example = "1")
	public Integer is_promoter;

	@Schema(description = "开店状态 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝（缺省 0）", example = "0")
	public Integer shop_status;

	@Schema(description = "审核拒绝原因（null → 空串）", example = "")
	public String reason;

	@Schema(description = "是否禁用（本列表恒 0，过滤条件）", example = "0")
	public Integer disabled;

	@Schema(description = "是否有购买记录（可 null）", example = "0")
	public Integer is_buy;

	@Schema(description = "推广员名称（null → 空串）", example = "")
	public String promoter_name;

	@Schema(description = "地区 ID（null → 空串）", example = "")
	public String regions_id;

	@Schema(description = "地址（null → 空串）", example = "")
	public String address;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700000000")
	public Integer updated;

	@Schema(description = "会员手机号（摘要批量查，uid≤0 或查无 → 空串）", example = "13800138000")
	public String mobile;

	@Schema(description = "推广员身份名（identity_id≤0 或查无 → 空串）", example = "")
	public String identity_name;

}
