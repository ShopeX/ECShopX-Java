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
 * 仅 OpenAPI 文档；报名记录列表成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.getRegistrationRecordList
 * → RegistrationActivityFrontGetRegistrationRecordListService）。
 *
 * <p>data 恒 2 键 {total_count, list}；list 元素恒 **37 键** =
 * 记录 24 键（record_no 覆盖为左补零字符串、content 覆盖为 JSON 数组、reason/remark 多语言覆盖）
 * + 活动摘要 8 键 + activity_info + create_date + created_date + status_name + action。
 *
 * <p>**与报名记录详情（registrationRecordInfo）的差异**：
 * 两个通知标志在本端点恒为布尔（null → false，详情为 null）；
 * activity_info 只有 **9 键且键集不同**（address/place/is_allow_duplicate/intro/pics/start_time/status_name/area/area_name，
 * **无 is_offline_verify**），其中 start_time 是「yyyy-MM-dd 周X HH:mm」中文星期文本；
 * 本端点**不做活动详情多语言覆盖**（只覆盖顶层 activity_name）；额外输出 create_date/created_date。
 *
 * <p>查询：company_id + user_id 恒过滤（claims 无 user_id 时按 0 查，通常空列表）；
 * 按 record_id 倒序分页；活动查无时摘要取空值且 activity_info 为 {}。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationRecordListSuccessEnvelope",
		description = "报名记录列表成功信封（标准 ApiResult；data={total_count,list}，list 元素 37 键）")
public class SelfserviceFrontRegistrationRecordListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页数据（恒 2 键）")
	public SelfserviceFrontRegistrationRecordListDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationRecordListData", description = "报名记录分页数据（2 键）")
	public static class SelfserviceFrontRegistrationRecordListDataDoc {

		@Schema(
				description = "命中总数（MyBatis-Plus count，**不受 activity_info 补全影响**；超 int 上限截断）",
				example = "2")
		public Integer total_count;

		@Schema(description = "当页记录（无命中 → []，此时不查活动表）")
		@ArraySchema(
				arraySchema = @Schema(description = "报名记录行数组（record_id 倒序）"),
				schema = @Schema(
						implementation =
								SelfserviceFrontRegistrationRecordListSuccessEnvelopeDoc
										.SelfserviceFrontRegistrationRecordListRowDoc.class))
		public List<SelfserviceFrontRegistrationRecordListRowDoc> list;
	}

	@Schema(name = "SelfserviceFrontRegistrationRecordListRow", description = "报名记录列表行（恒 37 键）")
	public static class SelfserviceFrontRegistrationRecordListRowDoc {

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

		@Schema(description = "报名状态（库内原值，未知值原样输出）", example = "pending")
		public String status;

		@Schema(
				description = "报名内容（**本端点由 DB JSON 字符串解码为数组**，元素为报名卡片；"
						+ "空白/非数组/解析失败 → **[]**，恒不为 null）")
		@ArraySchema(
				arraySchema = @Schema(description = "报名卡片数组"),
				schema = @Schema(implementation = SelfserviceFrontRegistrationContentCardDoc.class))
		public List<Object> content;

		@Schema(description = "审核不通过原因（**多语言覆盖**；可 null）", example = "", nullable = true)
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

		@Schema(description = "备注（**多语言覆盖**；可 null）", example = "", nullable = true)
		public String remark;
		@Schema(description = "活动名称（**顶层多语言覆盖**；活动查无 → 空串）", example = "线下沙龙")
		public String activity_name;

		@Schema(description = "活动开始时间（Unix 秒；活动查无 → 0）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "活动结束时间（Unix 秒；活动查无 → 0）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "参与次数上限（**活动行 join_limit 为 null 时取 1**；活动查无 → 0）", example = "10")
		public Integer join_limit;

		@Schema(description = "是否短信通知（**恒布尔**：活动列为 null 或活动查无 → false）", example = "true")
		public Boolean is_sms_notice;

		@Schema(description = "是否小程序通知（**恒布尔**：活动列为 null 或活动查无 → false）", example = "true")
		public Boolean is_wxapp_notice;

		@Schema(description = "活动开始时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss；0/null 或活动查无 → 空串）", example = "2026-12-10 08:00:00")
		public String start_date;

		@Schema(description = "活动结束时间文本（同上规则）", example = "2026-12-13 08:00:00")
		public String end_date;

		@Schema(description = "活动补充信息（**9 键，键集与详情端点不同**；活动查无 → {}）")
		public SelfserviceFrontRegistrationRecordListActivityInfoDoc activity_info;

		@Schema(
				description = "报名创建时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss；created 为 0/null → 空串）",
				example = "2026-12-07 20:00:00")
		public String create_date;

		@Schema(description = "**与 create_date 同值的别名键**（两键恒同时输出）", example = "2026-12-07 20:00:00")
		public String created_date;

		@Schema(
				description = "报名状态文案（i18n：待审核/已通过/已拒绝/已核销/已取消；未知状态原样返回；空白 → 空串）",
				example = "待审核")
		public String status_name;

		@Schema(description = "可执行动作（恒 3 键 cancel/edit/apply，复用详情端点同一 schema）")
		public SelfserviceFrontRegistrationRecordInfoSuccessEnvelopeDoc.SelfserviceFrontRegistrationRecordActionDoc action;
	}

	@Schema(
			name = "SelfserviceFrontRegistrationRecordListActivityInfo",
			description = "列表活动补充信息（9 键；**无 is_offline_verify**，start_time 为中文星期文本；活动查无时为 {}）")
	public static class SelfserviceFrontRegistrationRecordListActivityInfoDoc {

		@Schema(description = "地址（**本端点不做多语言覆盖**）", example = "示例路 1 号")
		public String address;

		@Schema(description = "场所（**本端点不做多语言覆盖**）", example = "示例会场")
		public String place;

		@Schema(description = "是否允许重复报名（0/1；驱动 action.apply）", example = "0")
		public Integer is_allow_duplicate;

		@Schema(description = "活动简介（**本端点不做多语言覆盖**）", example = "")
		public String intro;

		@Schema(description = "活动图片（**本端点不做多语言覆盖**）", example = "")
		public String pics;

		@Schema(
				description = "活动开始时间文本（**Asia/Shanghai「yyyy-MM-dd 周X HH:mm」**，如 2026-12-10 四 08:00；≤0 → 空串）",
				example = "2026-12-10 四 08:00")
		public String start_time;

		@Schema(description = "活动状态文案（i18n：待开始/已结束/进行中）", example = "进行中")
		public String status_name;

		@Schema(description = "活动城市（库内原值；area_name 按逗号切分取其中的数字 ID 查 address.label）", example = "上海市")
		public String area;

		@Schema(description = "地区展示名（数字 ID 命中 address.label 后无分隔符拼接；无有效 ID → 空串）", example = "")
		public String area_name;
	}
}
