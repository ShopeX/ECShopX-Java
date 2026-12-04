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
 * 仅 OpenAPI 文档；新增报名活动请求体（**类型化 @FlexibleBody RegistrationActivityCreateRequest DTO**（未知键忽略））。
 * JSON 请求（Content-Type 含 application/json）：28 键均可由同名 query 回填——标量仅 body 缺失/空白时回填，
 * 结构化键（area/show_fields/pics/member_level/enterprise_ids/distributor_ids）仅 body null 时按 JSON 文本解析回填（非法 JSON → 422「参数 JSON 无效」；
 * 整数键非法 → 422「{key} 无效」）。非 JSON 请求：activity_id 与上述 6 个结构化键由扁平参数回填。
 * company_id 取 Operator JWT（缺失/空白/非数字/≤0 → 422「company_id 无效」），不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationActivityCreateBody")
public class SelfserviceRegistrationActivityCreateBodyDoc {

	@Schema(description = "活动ID（DTO 接受该键，但**创建流程不读取**（仅更新使用）；JSON 同名 query 仅在 body 缺失时回填）", example = "101")
	public Long activity_id;

	@Schema(description = "表单模板ID（selfservice_form_template.id；可选，缺省 0；不校验存在性，原样落库 temp_id）", example = "1")
	public Long temp_id;

	@Schema(description = "活动名称（**必填非空**（trim 后落库）；缺失/空白 → 422「活动名称必填」；写多语言表）", requiredMode = Schema.RequiredMode.REQUIRED, example = "新品试吃报名")
	public String activity_name;

	@Schema(description = "开始时间（**必填**，Unix 秒；数字或纯数字字符串（负号/小数点均判非法）；缺失/空白 → 422「开始时间必填」；非数字/溢出 → 422「开始时间格式无效」；**不校验开始<结束**）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765000000")
	public Object start_time;

	@Schema(description = "结束时间（**必填**，Unix 秒；规则同 start_time；文案为「结束时间必填」/「结束时间格式无效」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765600000")
	public Object end_time;

	@Schema(description = "报名人数上限（可选整数；缺省实体默认 0；非数字 JSON 绑定失败）", example = "50")
	public Integer join_limit;

	@Schema(description = "是否短信通知（真值判定：true（布尔）/字符串 true（忽略大小写）/1；其余（含缺省）→ false 落库；**副作用：按此结果开启/关闭本公司短信模板 registration_result_notice**）", example = "true")
	public Object is_sms_notice;

	@Schema(description = "是否小程序通知（真值判定同 is_sms_notice；缺省 false）", example = "false")
	public Object is_wxapp_notice;

	@Schema(description = "地区（可选；字符串原样落库；数组/对象序列化为 JSON 字符串落库并写多语言表；其他标量类型 → 422「area 无效」；JSON query 回填时须为合法 JSON 文本，否则 422「参数 JSON 无效」）")
	public Object area;

	@Schema(description = "活动地点（可选字符串，原样落库；写多语言表）", example = "科技园活动中心")
	public String place;

	@Schema(description = "详细地址（可选字符串，原样落库；写多语言表）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动简介（可选字符串，原样落库；写多语言表）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "报名表显示字段（可选；字符串原样落库；数组/对象序列化为 JSON 字符串落库；其他标量类型 → 422「show_fields 无效」）")
	public Object show_fields;

	@Schema(description = "活动图片（可选；字符串原样落库；数组/对象序列化为 JSON 字符串落库并写多语言表；其他标量类型 → 422「pics 无效」）")
	public Object pics;

	@Schema(description = "报名赠送积分（可选；数字截断取整/布尔→1或0/字符串须为整数（空白→0）；非整数字符串或其他类型 → 422「gift_points 无效」；缺省 0）", example = "100")
	public Object gift_points;

	@Schema(description = "是否允许重复报名（0/1 整型列；解析规则同 gift_points；文案「is_allow_duplicate 无效」；缺省 0）", example = "0")
	public Object is_allow_duplicate;

	@Schema(description = "是否允许取消报名（0/1 整型列；解析规则同 gift_points；文案「is_allow_cancel 无效」；缺省 0）", example = "1")
	public Object is_allow_cancel;

	@Schema(description = "是否线下核销（0/1 整型列；解析规则同 gift_points；文案「is_offline_verify 无效」；缺省 0）", example = "1")
	public Object is_offline_verify;

	@Schema(description = "报名是否需审核（0/1 整型列；解析规则同 gift_points；文案「is_need_check 无效」；缺省 0）", example = "0")
	public Object is_need_check;

	@Schema(description = "是否启用白名单（0/1 整型列；解析规则同 gift_points；文案「is_white_list 无效」；缺省 0）", example = "0")
	public Object is_white_list;

	@Schema(description = "企业ID列表（可选；数组元素 String.valueOf 后逗号拼接落库（null 元素跳过）；字符串原样落库；其他类型 → 422「enterprise_ids 无效」；缺省空串）")
	public Object enterprise_ids;

	@Schema(description = "分组编号（可选字符串，原样落库；缺省空串）", example = "G001")
	public String group_no;

	@Schema(description = "会员等级（可选；数组元素逗号拼接落库；字符串原样落库；其他类型 → 422「member_level 无效」；缺省 null）")
	public Object member_level;

	@Schema(description = "店铺ID列表（可选；逗号分隔字符串或数组（元素须为整数，否则 422「店铺ID列表无效」）；**拼接后的列值截断至 100 字符落库**，rel_shop 关联行按完整 ID 列表写入；空串/空数组视为未提供）")
	public Object distributor_ids;

	@Schema(description = "报名提示语（可选字符串，原样落库；写多语言表）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（可选字符串，原样落库；写多语言表）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（可选字符串，原样落库；写多语言表）", example = "<p>活动详情</p>")
	public String content;

	@Schema(description = "店铺ID（可选；缺省 0 落库 distributor_id；**distributor_ids 未提供且本值>0 时作为唯一店铺**（列值=本值，rel_shop 一行）；本值原样落库不做归属校验）", example = "0")
	public Long distributor_id;
}
