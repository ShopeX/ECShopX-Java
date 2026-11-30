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
 * 仅 OpenAPI 文档；设置推 OMS 设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setSendOmsSetting}（query 首个非空白值 + body 覆盖）→
 * {@code SendOmsSettingRedisService.saveZitiSendOms}（仅读 ziti_send_oms 一键：
 * Boolean true 或字面量 "true"（区分大小写、不 trim）→ true，其余含缺失/null → false；整键覆盖写入）。
 */
@Schema(
		name = "CompanysSendOmsSettingSetBody",
		description = "设置推 OMS 设置请求体（仅 ziti_send_oms 一键生效，其余键忽略；"
				+ "**未传键会被重置为 false**；query 与 body 同名键 body 优先）")
public class CompanysSendOmsSettingSetBodyDoc {

	@Schema(
			description = "自提订单推 OMS 开关（可选；仅 JSON 布尔 true 或字面量 \"true\"（区分大小写、不 trim）存 true；"
					+ "缺失/null/1/\"1\"/\"TRUE\"/带空白串均存 false）",
			example = "true")
	public Object ziti_send_oms;
}