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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；顺丰BSP设置保存请求体（SfbspController.setSfbspSetting，merged=query/form+body，body 覆盖）。
 * 仅读 1 键 config（SfbspSettingRedisService.setSfbspSetting:86-101：null → nullNode；其余 valueToTree
 * **整体 JSON 序列化透传**写 Redis SFBSPConfigSetting:{sha1(companyId)}，无键级校验）。
 * config 内消费键（SfbspTrackQueryService）：is_open（asText 严格 "true" 才启用，键缺失视为启用）、
 * accesscode/checkword（必填，空则跳过 BSP）、url（可选，空用官方缺省地址）。
 */
@Schema(name = "OrdersSfbspSettingSaveBody")
public class OrdersSfbspSettingSaveBodyDoc {

	@Schema(description = "顺丰BSP配置（可选；整体 JSON 序列化透传存储，无键级校验；缺失 → 存 null。"
			+ "消费键 is_open：字符串/布尔 true（asText 严格 \"true\"）→ 启用，键缺失视为启用；"
			+ "accesscode/checkword 必填；url 可选缺省官方地址）",
			example = "{\"is_open\":\"true\",\"accesscode\":\"EXAMPLE_ACCESSCODE\",\"checkword\":\"EXAMPLE_CHECKWORD\",\"url\":\"\"}")
	public Object config;
}