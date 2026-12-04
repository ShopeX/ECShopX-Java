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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新报名活动请求体（**类型化 @FlexibleBody RegistrationActivityCreateRequest DTO**（与创建共用，未知键忽略））。
 * JSON 请求：28 键可由同名 query 回填（标量仅 body 缺失/空白时；结构化键仅 body null 时按 JSON 文本解析，非法 → 422「参数 JSON 无效」）；
 * 非 JSON：activity_id 与 6 个结构化键由扁平参数回填。
 * **更新语义分三类**：必填（activity_id/activity_name/start_time/end_time）；缺省重置（temp_id、两通知开关、6 个整型列）；
 * 未传保留原值（join_limit、文本/结构化可选字段）。company_id 取 Operator JWT，不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationActivityUpdateBody")
public class SelfserviceRegistrationActivityUpdateBodyDoc {

	@Schema(description = "活动ID（**必填 >0**；缺失/≤0 → 422「活动ID必填」（按请求 Locale 取消息）；与 company_id、distributor_id 三联查定位，未命中 → 422「未查询到更新数据」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
	public Long activity_id;

	@Schema(description = "表单模板ID（**缺省重置为 0**（非保留原值）；不校验存在性）", example = "1")
	public Long temp_id;

	@Schema(description = "活动名称（**必填非空**（trim 后落库）；否则 422「活动名称必填」；写多语言表）", requiredMode = Schema.RequiredMode.REQUIRED, example = "新品试吃报名（改）")
	public String activity_name;

	@Schema(description = "开始时间（**必填**，Unix 秒；数字或纯数字字符串；缺失/空白 → 422「开始时间必填」；非法 → 422「开始时间格式无效」；**不校验开始<结束**）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765100000")
	public Object start_time;

	@Schema(description = "结束时间（**必填**，规则同 start_time；文案「结束时间必填」/「结束时间格式无效」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765700000")
	public Object end_time;

	@Schema(description = "报名人数上限（可选整数；**未传保留原值**）", example = "80")
	public Integer join_limit;

	@Schema(description = "是否短信通知（真值 true/1，其余（含缺省）→ **重置 false**；副作用：按此结果开关短信模板 registration_result_notice）", example = "true")
	public Object is_sms_notice;

	@Schema(description = "是否小程序通知（真值判定同上；缺省重置 false）", example = "true")
	public Object is_wxapp_notice;

	@Schema(description = "地区（字符串原样/数组对象序列化 JSON 落库；其他标量 → 422「area 无效」；**未传保留原值**；传值时写多语言表）")
	public Object area;

	@Schema(description = "活动地点（可选字符串；未传保留原值；传值时写多语言表）", example = "科技园活动中心（改）")
	public String place;

	@Schema(description = "详细地址（可选字符串；未传保留原值；传值时写多语言表）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动简介（可选字符串；未传保留原值；传值时写多语言表）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "报名表显示字段（字符串原样/数组对象序列化 JSON；其他标量 → 422「show_fields 无效」；未传保留原值）")
	public Object show_fields;

	@Schema(description = "活动图片（规则同 area；文案「pics 无效」；传值时写多语言表）")
	public Object pics;

	@Schema(description = "报名赠送积分（数字截断/布尔→1或0/字符串须整数（空白→0）；非法 → 422「gift_points 无效」；**缺省重置 0**）", example = "200")
	public Object gift_points;

	@Schema(description = "是否允许重复报名（0/1；解析同 gift_points；**缺省重置 0**；文案「is_allow_duplicate 无效」）", example = "0")
	public Object is_allow_duplicate;

	@Schema(description = "是否允许取消报名（0/1；**缺省重置 0**；文案「is_allow_cancel 无效」）", example = "1")
	public Object is_allow_cancel;

	@Schema(description = "是否线下核销（0/1；**缺省重置 0**；文案「is_offline_verify 无效」）", example = "1")
	public Object is_offline_verify;

	@Schema(description = "报名是否需审核（0/1；**缺省重置 0**；文案「is_need_check 无效」）", example = "0")
	public Object is_need_check;

	@Schema(description = "是否启用白名单（0/1；**缺省重置 0**；文案「is_white_list 无效」）", example = "0")
	public Object is_white_list;

	@Schema(description = "企业ID列表（数组逗号拼接/字符串原样；其他类型 → 422「enterprise_ids 无效」；**未传保留原值**）")
	public Object enterprise_ids;

	@Schema(description = "分组编号（可选字符串；未传保留原值）", example = "G001")
	public String group_no;

	@Schema(description = "会员等级（数组逗号拼接/字符串原样；其他类型 → 422「member_level 无效」；未传保留原值）")
	public Object member_level;

	@Schema(description = "店铺ID列表（逗号分隔字符串或整数数组，非法元素 → 422「店铺ID列表无效」；列值截断 100 字符；**未传且 distributor_id≤0 时置空串并删光 rel_shop 关联、补 distributor_id=0 一行**；传值时按完整列表重建关联）")
	public Object distributor_ids;

	@Schema(description = "报名提示语（可选字符串；未传保留原值；传值时写多语言表）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（可选字符串；未传保留原值；传值时写多语言表）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（可选字符串；未传保留原值；传值时写多语言表）", example = "<p>活动详情（改）</p>")
	public String content;

	@Schema(description = "店铺ID（**参与定位过滤**：须与库内 distributor_id 相等（缺省按 0 匹配），否则 422「未查询到更新数据」；distributor_ids 未提供且本值>0 时作为唯一店铺）", example = "0")
	public Long distributor_id;
}
