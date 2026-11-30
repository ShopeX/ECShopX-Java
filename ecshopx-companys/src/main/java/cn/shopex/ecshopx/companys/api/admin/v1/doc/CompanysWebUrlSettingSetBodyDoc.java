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
 * 仅 OpenAPI 文档；配置外部链接请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveWebUrlSetting}（query 首个非空白值 + body 覆盖）→
 * {@code WebUrlSettingRedisService.buildFourKeysFromMerged}（仅读 FOUR_KEYS 四键，值原样透传，
 * 缺失键归 null；其余键忽略）→ saveFourKeys 整键覆盖写入。
 */
@Schema(
		name = "CompanysWebUrlSettingSetBody",
		description = "配置外部链接请求体（仅 mycoach/aftersales/classhour/arranged 四键生效，其余键忽略；"
				+ "**未传键会被重置为 null**；query 与 body 同名键 body 优先）")
public class CompanysWebUrlSettingSetBodyDoc {

	@Schema(description = "我的教练外部链接（可选；值原样透传存储，通常为 URL 字符串；缺失存 null）",
			example = "https://example.com/mycoach")
	public Object mycoach;

	@Schema(description = "售后外部链接（可选；值原样透传存储；缺失存 null）",
			example = "https://example.com/aftersales")
	public Object aftersales;

	@Schema(description = "课时外部链接（可选；值原样透传存储；缺失存 null）",
			example = "https://example.com/classhour")
	public Object classhour;

	@Schema(description = "预约外部链接（可选；值原样透传存储；缺失存 null）",
			example = "https://example.com/arranged")
	public Object arranged;
}