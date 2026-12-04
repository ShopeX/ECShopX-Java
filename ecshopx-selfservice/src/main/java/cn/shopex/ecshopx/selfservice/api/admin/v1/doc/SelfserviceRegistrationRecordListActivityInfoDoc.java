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
 * 仅 OpenAPI 文档；报名记录列表行 activity_info（活动存在时恒 9 键；活动缺失 → **{}**）。
 * **活动按 selectBatchIds 直查不带公司过滤（实现如此）**；本嵌套不做活动文本多语言覆盖（仅顶层 activity_name 覆盖）。
 */
@Schema(name = "SelfserviceRegistrationRecordListActivityInfo")
public class SelfserviceRegistrationRecordListActivityInfoDoc {

	@Schema(description = "详细地址", example = "科苑路 15 号")
	public String address;

	@Schema(description = "活动地点", example = "科技园活动中心")
	public String place;

	@Schema(description = "是否允许重复报名（0/1）", example = "0")
	public Integer is_allow_duplicate;

	@Schema(description = "活动简介", example = "新品试吃线下活动")
	public String intro;

	@Schema(description = "活动图片（JSON 字符串）", example = "[\"https://cdn.example.com/reg/1.jpg\"]")
	public String pics;

	@Schema(description = "活动开始展示串（**yyyy-MM-dd 周X HH:mm，固定 Asia/Shanghai**，如 2025-12-06 六 12:26；start_time≤0 → 空串）", example = "2025-12-06 六 12:26")
	public String start_time;

	@Schema(description = "活动状态文案（待开始/已结束/进行中，按请求 Locale）", example = "进行中")
	public String status_name;

	@Schema(description = "地区（落库原值）", example = "110000,110100")
	public String area;

	@Schema(description = "地区名称（area 数字 token 查 address.label 无分隔符拼接；空/无数字 token → 空串）", example = "北京市市辖区")
	public String area_name;
}
