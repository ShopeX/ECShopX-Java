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
 * 仅 OpenAPI 文档；报名记录详情 activity_info（活动存在且属于当前公司时恒 13 键；否则**空对象 {}**）。
 * 9 个活动文本字段按请求语言多语言覆盖（失败静默）。
 */
@Schema(name = "SelfserviceRegistrationRecordInfoActivityInfo")
public class SelfserviceRegistrationRecordInfoActivityInfoDoc {

	@Schema(description = "是否线下核销（0/1）", example = "1")
	public Integer is_offline_verify;

	@Schema(description = "是否允许重复报名（0/1）", example = "0")
	public Integer is_allow_duplicate;

	@Schema(description = "详细地址（可被多语言覆盖）", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动地点（可被多语言覆盖）", example = "科技园活动中心")
	public String place;

	@Schema(description = "活动简介（可被多语言覆盖）", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "活动图片（JSON 字符串；可被多语言覆盖）", example = "[\"https://cdn.example.com/reg/1.jpg\"]")
	public String pics;

	@Schema(description = "地区（落库原值；可被多语言覆盖）", example = "110000,110100")
	public String area;

	@Schema(description = "活动名称（可被多语言覆盖；与顶层 activity_name 各自覆盖）", example = "新品试吃报名")
	public String activity_name;

	@Schema(description = "报名提示语（可被多语言覆盖）", example = "每人限报一次")
	public String join_tips;

	@Schema(description = "提交表单提示语（可被多语言覆盖）", example = "提交后请等待审核")
	public String submit_form_tips;

	@Schema(description = "活动详情富文本（可被多语言覆盖）", example = "<p>活动详情</p>")
	public String content;

	@Schema(description = "活动状态文案（待开始/已结束/进行中，按请求 Locale；start_time>now → 待开始；end_time<now → 已结束；否则进行中）", example = "进行中")
	public String status_name;

	@Schema(description = "地区名称（area 逗号拆分→数字 token 查 address.label 无分隔符拼接；空/无数字 token → 空串；按覆盖前的 area 计算）", example = "北京市市辖区")
	public String area_name;
}
