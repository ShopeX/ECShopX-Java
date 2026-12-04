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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板状态变更请求体（**类型化 @FlexibleBody PagesTemplateModifyStatusRequest DTO，4 键**，未知键忽略）。
 * status/timer_status 至少一个非 0（均缺失/0 → 422「无效的状态变更操作」）；**值 0 的键不更新对应列**。
 * status=1 启用（**同组（regionauth+distributor+weapp_pages）其他启用模板批量置 2**，记启用时间）；
 * status=2 停用（平台模板且组内启用数≤1 → 422「至少开启一套模版」）；
 * timer_status=1 定时启用（timer_time 必填；当前已启用 → 422；组内已有定时 → 422「已有启用的定时模版」）。
 * timer_time 多格式日期时间（yyyy-MM-dd[ T]HH:mm:ss[.SSS]、yyyy/MM/dd、纯日期；Asia/Shanghai；**解析失败静默置 0**）。
 * pages_template_id 必填>0 且属当前公司未删除（否则 422「无效的模板」）。company_id 取 Operator JWT。
 */
@Schema(name = "ThemePagesTemplateModifyStatusBody")
public class ThemePagesTemplateModifyStatusBodyDoc {

	@Schema(description = "模板ID（**必填>0**；缺失/≤0/不存在/已删除/跨公司 → 422「无效的模板」）",
			example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
	public Long pages_template_id;

	@Schema(description = "启用状态（1=启用（互斥切换）/2=停用；0/null 不更新；与 timer_status 至少一个非 0）", example = "1")
	public Integer status;

	@Schema(description = "定时状态（1=定时启用（须 timer_time）/2=取消定时；0/null 不更新）", example = "0")
	public Integer timer_status;

	@Schema(description = "定时启用时间（timer_status=1 时**必填非空**否则 422「定时启用缺少必要参数」；多格式日期时间（Asia/Shanghai）；解析失败/空白落 0）",
			example = "2026-12-10 08:00:00")
	public String timer_time;
}
