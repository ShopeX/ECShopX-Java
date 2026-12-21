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
		name = "CompanysWxExternalRoutesCreateBody",
		description = "创建外部小程序路径请求体（wx_external_config_id/route_name/route_info 必填）")
public class CompanysWxExternalRoutesCreateBodyDoc {

	@Schema(
			description = "外部小程序配置 ID（必填；缺失/空白 → 422 请填写配置ID；不存在 → 422 外部小程序配置不存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "5")
	public Object wx_external_config_id;

	@Schema(
			description = "页面名称（必填；缺失/空白 → 422 请填写页面名称）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "首页")
	public Object route_name;

	@Schema(
			description = "页面路径（必填；缺失/空白 → 422 请填写页面路径；同配置下已存在 → 422 路径已存在）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "pages/index/index")
	public Object route_info;

	@Schema(description = "描述（可选；缺失/null 归空串）", example = "小程序首页")
	public Object route_desc;
}
