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
 * 仅 OpenAPI 文档；快递配置保存请求体（KuaidiController.setKuaidiSetting，merged=query/form+body，body 覆盖）。仅读 2 键：
 * kuaidi_type（**必填**：String.valueOf+trim 后须 kdniao/kuaidi100，缺失/空白/其他 → BadRequest「快递类型无效」→ 嵌入 422）；
 * config（可选，normalizeConfigToJsonNode:90-108：null → nullNode；Map → 对象树；String → readTree 为对象则用之，
 * 否则〔含解析失败〕**原文本 TextNode 存储**；其他类型 valueToTree）。整体透传存储，无键级校验。
 * config 内消费键（KuaidiSettingRedisService + Track 查询服务）：is_open（Boolean true 或字符串 "true" → 写
 * kuaidiTypeOpenConfig=本渠道，否则**删除启用标记**）；kdniao → EBusinessID/ApiKey（回退 appkey）/request_type（缺省 8001）；
 * kuaidi100 → app_key/app_secret。
 */
@Schema(name = "OrdersKuaidiSettingSaveBody")
public class OrdersKuaidiSettingSaveBodyDoc {

	@Schema(description = "快递渠道类型（**必填**；trim 后须 kdniao/kuaidi100，否则嵌入 422「快递类型无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"kdniao", "kuaidi100"}, example = "kdniao")
	public Object kuaidi_type;

	@Schema(description = "渠道配置（可选；对象/JSON 对象字符串原样存储；非对象字符串按原文本存储；null → null。"
			+ "is_open：Boolean true 或字符串 \"true\" → 启用本渠道，否则清除启用标记；"
			+ "kdniao 消费键 EBusinessID/ApiKey〔回退 appkey〕/request_type〔缺省 8001〕；kuaidi100 消费键 app_key/app_secret）",
			example = "{\"EBusinessID\":\"1234567\",\"ApiKey\":\"xxxx-xxxx-xxxx\",\"request_type\":\"8001\",\"is_open\":true}")
	public Object config;
}