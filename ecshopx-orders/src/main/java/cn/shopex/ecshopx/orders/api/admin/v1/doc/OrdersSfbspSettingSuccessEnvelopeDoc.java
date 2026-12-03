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
 * 仅 OpenAPI 文档；顺丰BSP设置成功信封（**标准 ApiResult**，SfbspController.getSfbspSetting:75）。
 * data 双形态（SfbspSettingRedisService.getSfbspSetting:70-84）：
 * Redis SFBSPConfigSetting:{sha1(companyId)} 缺失/空串/字面 "0"（加粗强调）/JSON 解析失败 → **[]（空数组）**；
 * 否则 **readTree 原样透传（任意 JSON 根，无归一化/无键改写）**。
 * 固定消费键（SfbspTrackQueryService.queryTracesIfApplicable:81-102，仅对象根生效）：
 * is_open（asText 严格 "true" 才启用；**键缺失视为启用**）、accesscode/checkword（必填，空则跳过 BSP）、
 * url（可选，空用官方缺省地址）。保存端 config 整体透传可含其他键（不列契约）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.sfbsp.setting.get")。
 */
@Schema(name = "OrdersSfbspSettingSuccessEnvelope")
public class OrdersSfbspSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "顺丰BSP配置：**存储 JSON 原样透传（通常对象）或 []（缺失/\"0\"/解析失败）**。"
			+ "消费键：is_open（严格 \"true\" 启用，键缺失视为启用）/accesscode/checkword（必填）/url（可选缺省官方地址）")
	public OrdersSfbspSettingDataDoc data;

	@Schema(name = "OrdersSfbspSettingData", description = "顺丰BSP配置对象（存储键透传；未配置时 data 为 []）")
	public static class OrdersSfbspSettingDataDoc {

		@Schema(description = "是否启用（消费方 asText 严格 \"true\" 才启用；**键缺失视为启用**；存储原样可能是布尔或字符串）",
				example = "true")
		public Object is_open;

		@Schema(description = "顺丰 BSP 接入编码（消费方必填，空则跳过 BSP 查询）", example = "EXAMPLE_ACCESSCODE")
		public String accesscode;

		@Schema(description = "顺丰 BSP 校验字（签名密钥；消费方必填）", example = "EXAMPLE_CHECKWORD")
		public String checkword;

		@Schema(description = "顺丰 BSP 接口地址（可选；空则用官方缺省地址）", example = "")
		public String url;
	}
}