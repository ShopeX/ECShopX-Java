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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增会员响应会员行（29 键，CREATE_MEMBER_BODY_MEMBER_KEYS）。
 * 证据：{@code AdminMemberCreateMemberService.buildCreateMemberSuccessBody}（:444-464）从 rawMember 逐键挑选 29 键：
 * **user_id 转字符串**；source_id/monitor_id/latest_source_id/latest_monitor_id 经 jsonNullIfUnsetId（0/空白 → null）；其余原样。
 * 类型来自 {@code Members} 域；reg_distributor/op_distributor 原始 int（本端点不覆盖名称）。
 */
@Schema(name = "MembersMemberCreateRow")
public class MembersMemberCreateRowDoc {

	@Schema(description = "会员 user_id（**字符串**）", example = "1")
	public String user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID（公司默认等级）", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（加密存储原值）", example = "13800138000")
	public String mobile;

	@Schema(description = "地区手机号（明文）", example = "13800138000")
	public String region_mobile;

	@Schema(description = "手机国家码（固定 86）", example = "86")
	public String mobile_country_code;

	@Schema(description = "用户卡号（Redis 分配 12 位）", example = "ABC123DEF456")
	public String user_card_code;

	@Schema(description = "线下卡号", example = "")
	public String offline_card_code;

	@Schema(description = "邀请人 ID（缺省 0）", example = "0")
	public Long inviter_id;

	@Schema(description = "来源（缺省 default）", example = "default")
	public String source_from;

	@Schema(description = "来源 ID（0/空白 → null）", example = "null")
	public Long source_id;

	@Schema(description = "监控 ID（0/空白 → null）", example = "null")
	public Long monitor_id;

	@Schema(description = "最近来源 ID（0/空白 → null）", example = "null")
	public Long latest_source_id;

	@Schema(description = "最近监控 ID（0/空白 → null）", example = "null")
	public Long latest_monitor_id;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "是否使用积分（boolean）", example = "false")
	public Boolean use_point;

	@Schema(description = "小程序 appid", example = "")
	public String wxa_appid;

	@Schema(description = "支付宝 appid", example = "")
	public String alipay_appid;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "是否禁用（boolean；新建固定 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "备注", example = "")
	public String remarks;

	@Schema(description = "第三方数据（JSON 字符串）", example = "")
	public String third_data;

	@Schema(description = "注册门店 ID（原始 int，缺省 0）", example = "0")
	public Integer reg_distributor;

	@Schema(description = "注册导购", example = "")
	public String reg_salesperson;

	@Schema(description = "首购导购", example = "")
	public String fp_salesperson;

	@Schema(description = "是否有首购（boolean）", example = "false")
	public Boolean has_fp;

	@Schema(description = "是否成为好友（boolean）", example = "false")
	public Boolean is_become_friend;

	@Schema(description = "操作门店 ID（缺省 0）", example = "0")
	public Integer op_distributor;
}