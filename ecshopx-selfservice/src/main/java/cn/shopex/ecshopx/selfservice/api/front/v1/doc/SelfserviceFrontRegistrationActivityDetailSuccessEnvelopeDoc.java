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
 * 仅 OpenAPI 文档；报名活动详情成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.getRegistrationActivity
 * → RegistrationActivityFrontGetRegistrationActivityService）。
 *
 * <p>data 恒 **2 键 {total_join_num, activity_info}**：
 * <ul>
 *   <li>{@code total_join_num} **仅在 join_limit 非 0 时真实统计**，否则恒 0；</li>
 *   <li>{@code activity_info} 基础 31 键 + status/status_name/start_date/end_date 4 键
 *       + **条件 record_info（登录会员才有）** + **条件 formdata（temp_id 非 0 才有）**，上限 37 键。</li>
 * </ul>
 *
 * <p>活动名称/场所/地区/地址/简介/提示/内容/图片按请求语言多语言覆盖；
 * 记录的 reason/remark、表单的 tem_name/content/header_* 亦按语言覆盖。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationActivityDetailSuccessEnvelope",
		description = "报名活动详情成功信封（标准 ApiResult；data 2 键，activity_info 上限 37 键）")
public class SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动详情（恒 2 键）")
	public SelfserviceFrontRegistrationActivityDetailDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationActivityDetailData", description = "活动详情数据（2 键）")
	public static class SelfserviceFrontRegistrationActivityDetailDataDoc {

		@Schema(
				description = "报名总数（**仅 join_limit 非 0 时按活动统计，否则恒 0**）",
				example = "0")
		public Integer total_join_num;

		@Schema(description = "活动信息（35 固定键 + 条件 record_info/formdata）")
		public SelfserviceFrontRegistrationActivityInfoDoc activity_info;
	}

	@Schema(
			name = "SelfserviceFrontRegistrationActivityInfo",
			description = "活动信息（35 固定键 + 条件 record_info / formdata）")
	public static class SelfserviceFrontRegistrationActivityInfoDoc {

		@Schema(description = "报名活动 ID", example = "12")
		public Long activity_id;

		@Schema(description = "报名表单模板 ID（非 0 时才有 formdata）", example = "0", nullable = true)
		public Long temp_id;

		@Schema(description = "活动名称（**多语言覆盖**）", example = "线下沙龙")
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

		@Schema(description = "地区（**多语言覆盖**）", example = "上海市")
		public String area;

		@Schema(description = "场所（**多语言覆盖**）", example = "示例会场")
		public String place;

		@Schema(description = "地址（**多语言覆盖**）", example = "示例路 1 号")
		public String address;

		@Schema(description = "活动简介（**多语言覆盖**）", example = "")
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

		@Schema(description = "参与提示文案（**多语言覆盖**）", example = "")
		public String join_tips;

		@Schema(description = "表单提交提示文案（**多语言覆盖**）", example = "")
		public String submit_form_tips;

		@Schema(description = "活动内容（**多语言覆盖**）", example = "")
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
				description = "**条件键（claims.user_id >0 才出现）**：当前会员在该活动的报名记录数组（无记录 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "当前会员的报名记录"),
				schema = @Schema(
						implementation =
								SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc
										.SelfserviceFrontRegistrationRecordBriefDoc.class))
		public List<SelfserviceFrontRegistrationRecordBriefDoc> record_info;

		@Schema(
				description = "**条件键（temp_id 非 0 才出现）**：报名表单 —— 模板查无为 **空数组 []**，"
						+ "否则为表单行对象（14 键，content/key_index 为 JSON 解码值）",
				oneOf = {SelfserviceFrontRegistrationFormRowDoc.class, List.class})
		public Object formdata;
	}

	/** 会员报名记录摘要（5 键 + 条件 created_date）。 */
	@Schema(name = "SelfserviceFrontRegistrationRecordBrief", description = "会员报名记录摘要（5 键 + 条件 created_date）")
	public static class SelfserviceFrontRegistrationRecordBriefDoc {

		@Schema(description = "报名记录 ID", example = "9001")
		public Long record_id;

		@Schema(description = "报名状态（pending/passed/rejected/verified/canceled）", example = "pending")
		public String status;

		@Schema(description = "审核不通过原因（**多语言覆盖**；可 null）", example = "", nullable = true)
		public String reason;

		@Schema(description = "备注（**多语言覆盖**；null → 空串）", example = "")
		public String remark;

		@Schema(description = "创建时间（Unix 秒；可 null）", example = "1765123200", nullable = true)
		public Integer created;

		@Schema(
				description = "**条件键（created 非 null 且非 0）**：创建时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss）",
				example = "2026-12-07 20:00:00")
		public String created_date;
	}

	/** 表单模板行（FormTemplateApiRowAssembler.toRow，14 键）。 */
	@Schema(name = "SelfserviceFrontRegistrationFormRow", description = "报名表单模板行（14 键）")
	public static class SelfserviceFrontRegistrationFormRowDoc {

		@Schema(description = "模板 ID", example = "3")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "头图背景（**多语言覆盖**）", example = "")
		public String header_bg_pic;

		@Schema(description = "头部高度", example = "")
		public String header_height;

		@Schema(description = "模板名（**多语言覆盖**）", example = "报名表单")
		public String tem_name;

		@Schema(
				description = "表单字段配置（**DB JSON 解码**；空/非法 → []；多语言覆盖后再尝试解码）",
				example = "[]")
		public Object content;

		@Schema(description = "模板状态（缺省 1）", example = "1")
		public Integer status;

		@Schema(description = "表单样式", example = "")
		public String form_style;

		@Schema(description = "头部链接标题（**多语言覆盖**）", example = "")
		public String header_link_title;

		@Schema(description = "头部标题（**多语言覆盖**）", example = "")
		public String header_title;

		@Schema(description = "底部标题", example = "")
		public String bottom_title;

		@Schema(description = "字段索引（**DB JSON 解码**；空/非法 → []）", example = "[]")
		public Object key_index;

		@Schema(description = "模板类型", example = "")
		public String tem_type;
	}
}
