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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
		name = "CompanysWxExternalRoutesUpdateBody",
		description = "更新外部小程序路径请求体（route_name/route_info 必填；wx_external_routes_id 可由 body 或路径参数提供）")
public class CompanysWxExternalRoutesUpdateBodyDoc {

	@Schema(description = "路径 ID（可选；缺失时回退取 URL 路径参数；均空白 → 422 请填写路径ID）", example = "12")
	public Object wx_external_routes_id;

	@Schema(description = "外部小程序配置 ID（可选；缺失时按当前记录所属配置查重）", example = "5")
	public Object wx_external_config_id;

	@Schema(
			description = "页面名称（必填；缺失/空白 → 422 请填写页面名称）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "首页")
	public Object route_name;

	@Schema(
			description = "页面路径（必填；缺失/空白 → 422 请填写小程序路径；同配置排除自身已存在 → 422 路径已存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "pages/index/index")
	public Object route_info;

	@Schema(description = "描述（可选；携带且非 null 才更新，缺失保留原值）", example = "小程序首页")
	public Object route_desc;
}
