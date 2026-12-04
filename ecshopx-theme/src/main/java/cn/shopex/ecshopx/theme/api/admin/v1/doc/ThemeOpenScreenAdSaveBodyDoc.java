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
 * 仅 OpenAPI 文档；开屏广告设置保存请求体（**类型化 @FlexibleBody OpenScreenAdSaveRequest DTO，11 键（标量均 String，ad_url 为任意 JSON）**，未知键忽略）。
 * 必填：ad_material（trim 非空「请上传广告素材」）/is_enable（纯数字「请选择是否启用」）/show_time（always|first「请选择曝光时间」）/
 * waiting_time（纯数字「请设置秒数」）。start_time/end_time 可选纯数字（非法 → 各自「请选择展示开始/结束时间」；缺省 0/2147483647）。
 * material_type/is_jump 可选整数（非法 → 422「操作失败」；缺省 null）；position/app 字符串原值；ad_url 序列化落库（查询端解析回传）。
 * company_id 取 Operator JWT。**upsert：每公司一行**。校验失败均 HTTP 200 嵌入 422。
 */
@Schema(name = "ThemeOpenScreenAdSaveBody")
public class ThemeOpenScreenAdSaveBodyDoc {

	@Schema(description = "广告素材 URL（**必填** trim 非空，否则 422「请上传广告素材」）",
			example = "https://cdn.example.com/ad/splash.jpg", requiredMode = Schema.RequiredMode.REQUIRED)
	public String ad_material;

	@Schema(description = "是否启用（**必填纯数字字符串**（0/1 语义；其他数字也落库）；否则 422「请选择是否启用」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public String is_enable;

	@Schema(description = "曝光时间（**必填** always=每次 / first=仅首次；否则 422「请选择曝光时间」）",
			example = "first", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"always", "first"})
	public String show_time;

	@Schema(description = "位置（字符串原值；缺省 null）", example = "0")
	public String position;

	@Schema(description = "是否跳转（可选整数字符串；非法 → 422「操作失败」；缺省 null）", example = "1")
	public String is_jump;

	@Schema(description = "素材类型（可选整数字符串；非法 → 422「操作失败」；缺省 null）", example = "1")
	public String material_type;

	@Schema(description = "等待秒数（**必填纯数字字符串**；否则 422「请设置秒数」）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public String waiting_time;

	@Schema(description = "跳转配置（任意 JSON；序列化落库，查询端解析回传；null 落库文本 null）",
			example = "{\"type\":\"goods\",\"id\":3001}")
	public Object ad_url;

	@Schema(description = "应用端（字符串原值；缺省 null）", example = "0")
	public String app;

	@Schema(description = "展示开始（Unix 秒字符串；可选；非法 → 422「请选择展示开始时间」；缺省 0）", example = "0")
	public String start_time;

	@Schema(description = "展示结束（Unix 秒字符串；可选；非法 → 422「请选择展示结束时间」；缺省 2147483647）", example = "2147483647")
	public String end_time;
}
