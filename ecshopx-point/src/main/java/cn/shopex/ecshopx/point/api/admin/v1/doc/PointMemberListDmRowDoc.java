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


package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户积分列表达摩 CRM 分支行（**恒 20 键**，DmCrmPointDetailListHttpService.mapHopeItemToRow:149-234
 * + enrichListWithMemberSummaries 追加 username/name/mobile）。
 * **与本地分支异构**：无 id/outin_type/journal_type_desc；journal_type 为文案字符串；
 * 多 effect_time/order_remark/remark 3 键；created 为 Long（毫秒/1000）。
 * listsBranchHope 不做 effect_time 未来行剔除（区别于 H5 前台分支）。
 */
@Schema(name = "PointMemberListDmRow")
public class PointMemberListDmRowDoc {

	@Schema(description = "会员用户 ID（请求注入）", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "流水类型（**DM 分支为文案字符串**，memberIntegralCode 映射，未知 → 空串）", example = "消费积分")
	public String journal_type;

	@Schema(description = "积分描述（memberIntegralName）", example = "积分变更")
	public String point_desc;

	@Schema(description = "入账积分（intervalInout=1 → |intervalHistory|，否则 0）", example = "0")
	public Integer income;

	@Schema(description = "出账积分（intervalInout≠1 → |intervalHistory|，否则 0）", example = "50")
	public Integer outcome;

	@Schema(description = "关联订单号（orelationId 首个 - 前段）", example = "202311010001")
	public String order_id;

	@Schema(description = "创建时间（Unix 秒；createTime 毫秒/1000；缺失 0）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（**恒 0**）", example = "0")
	public Integer updated;

	@Schema(description = "外部 ID（**恒空串**）", example = "")
	public String external_id;

	@Schema(description = "操作员（**恒空串**）", example = "")
	public String operater;

	@Schema(description = "操作员备注（**恒空串**）", example = "")
	public String operater_remark;

	@Schema(description = "剩余积分（lastInterval；整数 int 否则 double；缺省 0）", example = "950")
	public Object s_point;

	@Schema(description = "本笔积分（|intervalHistory|）", example = "50")
	public Integer point;

	@Schema(description = "生效时间（Unix 秒；effectTime>0 才有值，否则 null）", example = "null")
	public Long effect_time;

	@Schema(description = "订单备注（orelationId--relationId 拼接）", example = "202311010001--R1")
	public String order_remark;

	@Schema(description = "备注（remark 原文）", example = "")
	public String remark;

	@Schema(description = "会员用户名（摘要查无 → 空串）", example = "user1")
	public String username;

	@Schema(description = "会员姓名（摘要查无 → 空串）", example = "张三")
	public String name;

	@Schema(description = "会员手机号（摘要查无 → 空串）", example = "13800138000")
	public String mobile;

}
