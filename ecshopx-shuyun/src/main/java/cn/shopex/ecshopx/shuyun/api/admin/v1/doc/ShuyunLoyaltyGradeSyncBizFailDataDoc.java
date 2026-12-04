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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；等级手动同步业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ShuyunLoyaltyGradeSyncBizFailData")
public class ShuyunLoyaltyGradeSyncBizFailDataDoc {

	@Schema(description = "错误文案：数云开放网关未就绪或未完成授权，暂无法同步等级（配置缺失/未启用/凭据或 token 缺失/已过期）/Virtual distributor not found for loyalty grade sync.（无自营虚拟店铺）/ Loyalty grade query failed（网关异常无文案）/网关异常原文案 / Loyalty grade query returned empty result. / Loyalty grade query missing grades array. / 等级同步失败（其他运行时异常无文案时）/ 运行时异常原文案（含批量保存异常）",
			example = "数云开放网关未就绪或未完成授权，暂无法同步等级")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
