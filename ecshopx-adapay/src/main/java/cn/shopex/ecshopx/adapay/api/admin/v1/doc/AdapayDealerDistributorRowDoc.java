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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经销商关联店铺列表行，对应
 * {@code DealerDistributorListMapper.selectDistributors} 10 列 +
 * {@code DealerDistributorListService} 派生 audit_state_name / mer_name。
 */
@Schema(name = "AdapayDealerDistributorRow", description = "经销商关联店铺列表行（12 键）")
public class AdapayDealerDistributorRowDoc {

	@Schema(description = "店铺 id（distribution_distributor.distributor_id）", example = "1")
	public Long distributor_id;

	@Schema(description = "店铺名称", example = "示例店铺")
	public String name;

	@Schema(description = "联系人（双重解密后明文；DataPass 屏蔽态脱敏）", example = "张三")
	public String contact;

	@Schema(description = "联系手机号（双重解密后明文；DataPass 屏蔽态脱敏）", example = "13800138000")
	public String mobile;

	@Schema(
			description =
					"分账配置（d.split_ledger_info JSON 解析为对象；空/解析失败为 null）。"
							+ "固定键 dealer_proportion / headquarters_proportion / adapay_fee_mode"
							+ "（adapay_fee_mode 为本接口筛选键，JSON_EXTRACT 精确匹配）；其余键透传",
			nullable = true,
			example = "{\"dealer_proportion\":10,\"headquarters_proportion\":90,\"adapay_fee_mode\":\"I\"}")
	public Object split_ledger_info;

	@Schema(description = "店铺地址（LEFT JOIN 缺失时显式 null）", nullable = true, example = "北京市东城区示例路1号")
	public String address;

	@Schema(description = "店铺创建时间（Unix 秒，d.created）", example = "1700000000")
	public Long created;

	@Schema(
			description =
					"审核状态展示码：adapay_member.audit_state A/0→2 审核中；E→3 入网成功；"
							+ "其余（含无会员记录 null）→1",
			example = "3")
	public String audit_state;

	@Schema(
			description =
					"审核状态名称：handleAuditStateName 按字母 A/0/E/C/B 匹配，但传入的是数字展示码 1/2/3，"
							+ "恒走 default 返回「未入网」（代码现状，照实记录）",
			example = "未入网")
	public String audit_state_name;

	@Schema(description = "经销商登录名（operators.username；LEFT JOIN 缺失时显式 null）", nullable = true, example = "dealer01")
	public String username;

	@Schema(description = "经销商 operator_id（operators.operator_id；缺失时显式 null）", nullable = true, example = "1")
	public Long operator_id;

	@Schema(
			description = "主商户名称（租户 adapay_merchant_entry.mer_name 首条；查无为 \"-\"，每行同值）",
			example = "-")
	public String mer_name;
}