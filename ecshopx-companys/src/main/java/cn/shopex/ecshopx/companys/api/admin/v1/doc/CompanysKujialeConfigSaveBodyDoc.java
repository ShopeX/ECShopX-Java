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

/**
 * 仅 OpenAPI 文档；酷家乐路由配置保存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveKujialeConfig}（query 首个非空白值 + body 覆盖）→
 * {@code validateKujialeSaveBody}（appKey/appSecret 均必填、须为字符串、trim 后非空）→
 * {@code KujialeConfigRedisService.writeConfig}（仅写 appKey/appSecret/updated 三键，其余键忽略）。
 */
@Schema(
		name = "CompanysKujialeConfigSaveBody",
		description =
				"酷家乐应用凭据请求体（仅读 appKey/appSecret 两键，其余键忽略；两键均必填、须为字符串"
						+ "（JSON 数值/布尔/对象/数组 →「须为字符串」）、trim 后非空；写入前 trim）")
public class CompanysKujialeConfigSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "酷家乐 appKey（必填：缺失/null/trim 后空串 →「酷家乐 appKey 不能为空」；"
					+ "非字符串 →「酷家乐 appKey 须为字符串」；trim 后写入）",
			example = "3001234567")
	public String appKey;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "酷家乐 appSecret（必填：缺失/null/trim 后空串 →「酷家乐 appSecret 不能为空」；"
					+ "非字符串 →「酷家乐 appSecret 须为字符串」；trim 后写入）",
			example = "9f8e7d6c5b4a3210")
	public String appSecret;
}