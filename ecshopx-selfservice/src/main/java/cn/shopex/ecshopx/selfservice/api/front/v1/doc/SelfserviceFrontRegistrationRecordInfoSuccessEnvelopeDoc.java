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
 * 仅 OpenAPI 文档；报名记录详情成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.getRegistrationRecordInfo
 * → RegistrationActivityFrontGetRegistrationRecordInfoService）。
 *
 * <p>data = 报名记录 24 键（**record_no 改为 4 位左补零字符串、content 改为 JSON 数组**）
 * + 活动摘要 8 键（activity_name/start_time/end_time/join_limit/is_sms_notice/is_wxapp_notice/start_date/end_date）
 * + activity_info + status_name + action = **35 键**。
 *
 * <p>**活动查无时**：活动摘要 8 键仍在但取空值（activity_name ""、时间 0、join_limit 0、两个通知标志 null、日期 ""），
 * **activity_info 为空对象 {}**。
 *
 * <p>**action 三键 cancel/edit/apply（0/1）**：活动未开始或已结束时三者全 0；
 * 否则 cancel 取决于 status ∈ pending|passed，edit 需 form_id>0 且 status ∈ pending|rejected，
 * apply 取决于活动 is_allow_duplicate 为真。
 *
 * <p>归属校验：selectById 不带公司过滤，record.user_id 为空或与 claims.user_id 不等 → 嵌入 422「信息有误」。
 *
 * <p>副作用：无（只读 SELECT；mobile/form_mobile 解密后输出）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationRecordInfoSuccessEnvelope",
		description = "报名记录详情成功信封（标准 ApiResult；data 35 键，含 activity_info 与 action）")
public class SelfserviceFrontRegistrationRecordInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "报名记录详情（35 键）")
	public SelfserviceFrontRegistrationRecordInfoDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationRecordInfoData", description = "报名记录详情（35 键）")
	public static class SelfserviceFrontRegistrationRecordInfoDataDoc {


		@Schema(description = "报名记录 ID", example = "9001")
		public Long record_id;

		@Schema(description = "报名活动 ID", example = "12")
		public Long activity_id;

		@Schema(description = "会员用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "会员手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
		public String wxapp_appid;

		@Schema(description = "微信 openid", example = "oABC1234567890")
		public String open_id;

		@Schema(
				description = "报名状态（pending/passed/rejected/verified/canceled；库内原值，未知值原样输出）",
				example = "pending")
		public String status;

		@Schema(
				description = "报名内容（**本端点由 DB JSON 字符串解码为数组**，元素为报名卡片；"
						+ "空白/非数组/解析失败 → **[]**，恒不为 null）")
		@ArraySchema(
				arraySchema = @Schema(description = "报名卡片数组"),
				schema = @Schema(implementation = SelfserviceFrontRegistrationContentCardDoc.class))
		public List<Object> content;

		@Schema(description = "审核不通过原因（可 null）", example = "", nullable = true)
		public String reason;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765209600")
		public Integer updated;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "审核时间（缺省 0）", example = "0")
		public Long verify_time;

		@Schema(description = "审核人（缺省空串）", example = "")
		public String verify_operator;

		@Schema(description = "真实姓名（缺省空串）", example = "张三")
		public String true_name;

		@Schema(description = "表单手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String form_mobile;

		@Schema(description = "分组编号（缺省空串）", example = "")
		public String group_no;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "报名编号（**本端点为字符串**：不足 4 位左补零，≥4 位原样；null → \"0000\"）", example = "0001")
		public String record_no;

		@Schema(description = "表单 ID（可 null）", example = "1", nullable = true)
		public Long form_id;

		@Schema(description = "获得积分（可 null）", example = "0", nullable = true)
		public Long get_points;

		@Schema(description = "核销码（可 null）", example = "0", nullable = true)
		public Long verify_code;

		@Schema(description = "是否白名单（可 null）", example = "0", nullable = true)
		public Long is_white_list;

		@Schema(description = "备注（可 null）", example = "", nullable = true)
		public String remark;
		@Schema(description = "活动名称（**多语言覆盖**；活动查无 → 空串）", example = "线下沙龙")
		public String activity_name;

		@Schema(description = "活动开始时间（Unix 秒；活动查无 → 0）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "活动结束时间（Unix 秒；活动查无 → 0）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "参与次数上限（**活动行 join_limit 为 null 时取 1**；活动查无 → 0）", example = "10")
		public Integer join_limit;

		@Schema(description = "是否短信通知（布尔；**活动查无 → null**）", example = "true", nullable = true)
		public Boolean is_sms_notice;

		@Schema(description = "是否小程序通知（布尔；**活动查无 → null**）", example = "true", nullable = true)
		public Boolean is_wxapp_notice;

		@Schema(description = "活动开始时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss；0/null 或活动查无 → 空串）", example = "2026-12-10 08:00:00")
		public String start_date;

		@Schema(description = "活动结束时间文本（同上规则）", example = "2026-12-13 08:00:00")
		public String end_date;

		@Schema(description = "活动补充信息（**活动查无时为空对象 {}**）")
		public SelfserviceFrontRegistrationRecordActivityInfoDoc activity_info;

		@Schema(
				description = "报名状态文案（i18n：待审核/已通过/已拒绝/已核销/已取消；未知状态原样返回；空白 → 空串）",
				example = "待审核")
		public String status_name;

		@Schema(description = "可执行动作（恒 3 键 cancel/edit/apply）")
		public SelfserviceFrontRegistrationRecordActionDoc action;
	}

	@Schema(
			name = "SelfserviceFrontRegistrationRecordActivityInfo",
			description = "活动补充信息（9 键；活动查无时为 {}）")
	public static class SelfserviceFrontRegistrationRecordActivityInfoDoc {

		@Schema(description = "是否线下核销（0/1）", example = "0")
		public Integer is_offline_verify;

		@Schema(description = "是否允许重复报名（0/1；驱动 action.apply）", example = "0")
		public Integer is_allow_duplicate;

		@Schema(description = "地址（**多语言覆盖**）", example = "示例路 1 号")
		public String address;

		@Schema(description = "场所（**多语言覆盖**）", example = "示例会场")
		public String place;

		@Schema(description = "活动简介（**多语言覆盖**）", example = "")
		public String intro;

		@Schema(description = "活动图片（**多语言覆盖**）", example = "")
		public String pics;

		@Schema(description = "活动状态文案（i18n：待开始/已结束/进行中）", example = "进行中")
		public String status_name;

		@Schema(description = "活动城市（库内原值；**多语言覆盖**；area_name 按逗号切分取其中的数字 ID 查 address.label）", example = "上海市")
		public String area;

		@Schema(description = "地区展示名（area 中数字 ID 命中 address.label 后**无分隔符拼接**；无有效 ID → 空串）", example = "")
		public String area_name;
	}

	@Schema(name = "SelfserviceFrontRegistrationRecordAction", description = "可执行动作（3 键，0/1）")
	public static class SelfserviceFrontRegistrationRecordActionDoc {

		@Schema(
				description = "可取消（活动未开始/已结束 → 0；否则 status ∈ pending|passed → 1）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer cancel;

		@Schema(
				description = "可编辑（活动未开始/已结束 → 0；否则需 form_id>0 且 status ∈ pending|rejected）",
				example = "0",
				allowableValues = {"0", "1"})
		public Integer edit;

		@Schema(
				description = "可再次报名（活动未开始/已结束 → 0；否则取决于活动 is_allow_duplicate 为真）",
				example = "0",
				allowableValues = {"0", "1"})
		public Integer apply;
	}
}
