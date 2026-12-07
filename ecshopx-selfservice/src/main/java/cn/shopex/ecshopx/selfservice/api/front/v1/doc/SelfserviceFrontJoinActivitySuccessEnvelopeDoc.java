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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；参加活动成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.joinActivity → RegistrationActivityFrontRegistrationSubmitService.joinActivity）。
 *
 * <p>data 恒 **2 键**：{@code record_data}（报名记录 24 键，与取消记录同一转换器）与
 * {@code activity_info}（活动信息 31 键，{@code toActivitySubmitInfoMap}）。
 *
 * <p>**副作用**：Redis 抢锁 {@code joinActivity:{userId}}（TTL 3s，重复点击 → 422「活动太火爆了，请稍后再试」）；
 * INSERT registration_record（无表单分支，true_name/content 为空）。
 */
@Schema(
		name = "SelfserviceFrontJoinActivitySuccessEnvelope",
		description = "参加活动成功信封（标准 ApiResult；data 恒 2 键 record_data/activity_info）")
public class SelfserviceFrontJoinActivitySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "报名结果（恒 2 键）")
	public SelfserviceFrontJoinActivityDataDoc data;

	@Schema(name = "SelfserviceFrontJoinActivityData", description = "报名结果（2 键）")
	public static class SelfserviceFrontJoinActivityDataDoc {

		@Schema(description = "报名记录（24 键，与取消记录同一转换器）")
		public SelfserviceFrontCancelRecordSuccessEnvelopeDoc.SelfserviceFrontCancelRecordDataDoc record_data;

		@Schema(description = "活动信息（31 键）")
		public SelfserviceFrontJoinActivityInfoDoc activity_info;
	}

	@Schema(name = "SelfserviceFrontJoinActivityInfo", description = "活动信息（31 键，DB 原值）")
	public static class SelfserviceFrontJoinActivityInfoDoc {

		@Schema(description = "报名活动 ID", example = "12")
		public Long activity_id;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "报名表单模板 ID（**本接口要求为空或 0**，否则 422「请填写报名表单」）", example = "0", nullable = true)
		public Long temp_id;

		@Schema(description = "活动名称", example = "线下沙龙")
		public String activity_name;

		@Schema(description = "地区", example = "上海市")
		public String area;

		@Schema(description = "场所", example = "示例会场")
		public String place;

		@Schema(description = "地址", example = "示例路 1 号")
		public String address;

		@Schema(description = "活动简介", example = "")
		public String intro;

		@Schema(description = "展示字段配置（**DB 字符串原样**）", example = "")
		public String show_fields;

		@Schema(description = "活动图片（**DB 字符串原样**）", example = "")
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

		@Schema(description = "企业 ID 集合（**DB 字符串原样**，缺省空串）", example = "")
		public String enterprise_ids;

		@Schema(description = "分组编号（缺省空串）", example = "")
		public String group_no;

		@Schema(description = "会员等级限制（可 null）", example = "", nullable = true)
		public String member_level;

		@Schema(description = "门店 ID 集合（**DB 字符串原样**，缺省空串）", example = "")
		public String distributor_ids;

		@Schema(description = "参与提示文案", example = "")
		public String join_tips;

		@Schema(description = "表单提交提示文案", example = "")
		public String submit_form_tips;

		@Schema(description = "活动内容", example = "")
		public String content;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "报名人数上限（缺省 0 表示不限）", example = "0")
		public Integer join_limit;

		@Schema(description = "是否短信通知（布尔，缺省 true）", example = "true")
		public Boolean is_sms_notice;

		@Schema(description = "是否小程序通知（布尔，缺省 true）", example = "true")
		public Boolean is_wxapp_notice;

		@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764806400")
		public Integer updated;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;
	}
}
