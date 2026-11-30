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
 * 仅 OpenAPI 文档；设置前端店铺展示开关请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setNostoresSetting}（query 首个非空白值 + body 覆盖）→
 * {@code validateNostoresStatusRequired}（nostores_status 必填、非 null、字符串形态 trim 非空）→
 * {@code NostoresSettingRedisService.writeWholePayload}（**整 merged map 原样 JSON 序列化写入，
 * 无白名单/无值归一**；nostores_status 为校验固定键，其余键透传存储并在 GET 读回）。
 */
@Schema(
		name = "CompanysNostoresSettingSaveBody",
		description =
				"前端店铺展示开关请求体（nostores_status 必填；整 merged map 原样存 Redis NostoresSetting:{companyId}，"
						+ "任意其余键透传存储并在 GET 读回。**写入不做值归一**：GET 读侧仅字符串 \"true\" 判开启，"
						+ "欲开启请传字符串 \"true\"；JSON 布尔 true 虽可写入但读回归一为 false）")
public class CompanysNostoresSettingSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "前端店铺展示开关（必填：缺失/null →「设置状态不能为空」；字符串形态 trim 后空串同样报错；"
					+ "其余取值不校验、原样存储。**读侧仅字符串 \"true\" 判 true**）",
			example = "true")
	public Object nostores_status;
}