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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；报名活动列表成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.getRegistrationActivityList
 * → RegistrationActivityFrontGetRegistrationActivityListService）。
 *
 * <p>data 恒 **2 键 {total_count, list}**（total_count 为 Integer，分页前 count）。
 *
 * <p>行 = 基础 31 键 + start_date/end_date + status/status_name + **area_name**
 * = **36 固定键**，另加 **条件 total_join_num（join_limit 非 0）** 与
 * **条件 record_info（claims.user_id>0）**，上限 38 键。
 *
 * <p>**与详情端点的差异**：列表**只覆盖 activity_name 的多语言**（其余文本保持 DB 原值），
 * 且**不输出 formdata**；额外给出 area_name（按 area 的 ID 串查地址 label 直接拼接）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationActivityListSuccessEnvelope",
		description = "报名活动列表成功信封（标准 ApiResult；data 2 键，行 36 固定键 + 2 条件键）")
public class SelfserviceFrontRegistrationActivityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动分页（恒 2 键）")
	public SelfserviceFrontRegistrationActivityListDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationActivityListData", description = "活动分页数据（2 键）")
	public static class SelfserviceFrontRegistrationActivityListDataDoc {

		@Schema(description = "活动总数（**Integer**，分页前 count）", example = "2")
		public Integer total_count;

		@Schema(description = "活动行（无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "活动行（无数据 → []）"),
				schema = @Schema(implementation = SelfserviceFrontRegistrationActivityListRowDoc.class))
		public List<SelfserviceFrontRegistrationActivityListRowDoc> list;
	}

	@Schema(
			name = "SelfserviceFrontRegistrationActivityListRow",
			description = "报名活动列表行（36 固定键 + 条件 total_join_num / record_info）")
	public static class SelfserviceFrontRegistrationActivityListRowDoc {


		@Schema(description = "报名活动 ID", example = "12")
		public Long activity_id;

		@Schema(description = "报名表单模板 ID（非 0 时才有 formdata）", example = "0", nullable = true)
		public Long temp_id;

		@Schema(description = "活动名称（**列表按语言覆盖 activity_name**）", example = "线下沙龙")
		public String activity_name;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "报名人数上限（0 表示不限；**非 0 时 total_join_num 才真实统计**）", example = "0")
		public Integer join_limit;

		@Schema(description = "是否短信通知（布尔）", example = "true")
		public Boolean is_sms_notice;

		@Schema(description = "是否小程序通知（布尔）", example = "true")
		public Boolean is_wxapp_notice;

		@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764806400")
		public Integer updated;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "地区（原始 ID 串；展示名见 area_name）", example = "上海市")
		public String area;

		@Schema(description = "场所", example = "示例会场")
		public String place;

		@Schema(description = "地址", example = "示例路 1 号")
		public String address;

		@Schema(description = "活动简介", example = "")
		public String intro;

		@Schema(description = "展示字段配置（**DB 字符串原样**）", example = "")
		public String show_fields;

		@Schema(description = "活动图片（**多语言覆盖**；DB 字符串原样）", example = "")
		public String pics;

		@Schema(description = "赠送积分", example = "0")
		public Integer gift_points;

		@Schema(description = "是否允许重复报名（0/1）", example = "0")
		public Integer is_allow_duplicate;

		@Schema(description = "是否允许取消（0/1）", example = "1")
		public Integer is_allow_cancel;

		@Schema(description = "是否线下核销（0/1）", example = "0")
		public Integer is_offline_verify;

		@Schema(description = "是否需要审核（0/1）", example = "0")
		public Integer is_need_check;

		@Schema(description = "是否白名单限制（0/1）", example = "0")
		public Integer is_white_list;

		@Schema(description = "企业 ID 集合（DB 字符串原样）", example = "")
		public String enterprise_ids;

		@Schema(description = "分组编号", example = "")
		public String group_no;

		@Schema(description = "会员等级限制（可 null）", example = "", nullable = true)
		public String member_level;

		@Schema(description = "门店 ID 集合（DB 字符串原样）", example = "")
		public String distributor_ids;

		@Schema(description = "参与提示文案", example = "")
		public String join_tips;

		@Schema(description = "表单提交提示文案", example = "")
		public String submit_form_tips;

		@Schema(description = "活动内容", example = "")
		public String content;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(
				description = "活动状态：start_time>now → waiting；end_time<now → end；否则 ongoing",
				example = "ongoing",
				allowableValues = {"waiting", "end", "ongoing"})
		public String status;

		@Schema(description = "状态文案（i18n：待开始 / 已结束 / 进行中）", example = "进行中")
		public String status_name;

		@Schema(description = "开始时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss；0/null → 空串）", example = "2026-12-10 08:00:00")
		public String start_date;

		@Schema(description = "结束时间文本（同上规则）", example = "2026-12-13 08:00:00")
		public String end_date;

		@Schema(
				description = "地区展示名（按 area 逗号 ID 串查 address.label **直接拼接，无分隔符**；无有效 ID → 空串）",
				example = "上海市上海市")
		public String area_name;

		@Schema(
				description = "**条件键（join_limit 非 0 才出现）**：该活动报名总数（按 activity_id 统计，不区分公司）",
				example = "3")
		public Integer total_join_num;

		@Schema(
				description = "**条件键（claims.user_id >0 才出现）**：当前会员在该活动的报名记录数组（无记录 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "当前会员的报名记录"),
				schema = @Schema(
						implementation =
								SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc
										.SelfserviceFrontRegistrationRecordBriefDoc.class))
		public List<SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc.SelfserviceFrontRegistrationRecordBriefDoc> record_info;
	}
}
