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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；旺店通配置保存请求体（**@FlexibleBody(required=false) Map，读取 is_open/sid/app_key/app_secret/shop_no 五键**，其余键忽略）。
 * 合并规则：JSON 请求 = 非空 query 单值 + body（body 覆盖同名 query）；非 JSON = body（无 body 时 query）。
 * is_open：仅布尔 true 或字符串 "true"（大小写敏感）判开启；其余四键 toString+trim（缺省空串）。
 * **开启时同步调旺店通店铺查询**（setting.Shop.queryShop，platform_id=127+shop_no，用本次 sid/app_key/app_secret）：
 * 调用异常/fail_msg → 422「调用旺店通失败:{原因}」；total_count=0/details 空/shop_id 缺失 → 422「店铺编码不存在」；
 * 校验通过写 shop_id（Long）。**保存语义：全量覆盖写（含 company_id），不保留旧缓存其他键**。company_id 取 Operator JWT。
 */
@Schema(name = "SystemLinkWdtErpSettingSetBody")
public class SystemLinkWdtErpSettingSetBodyDoc {

	@Schema(description = "是否开启对接（布尔 true 或字符串 \"true\" → true；其余含缺省 → false；**开启触发店铺编码远程校验**）", example = "true")
	public Object is_open;

	@Schema(description = "旺店通 sid（卖家账号；trim；开启时用于远程调用）", example = "wdt-sid-001")
	public String sid;

	@Schema(description = "接口 app_key（trim）", example = "wdt-ak-001")
	public String app_key;

	@Schema(description = "接口 app_secret（trim；查询端明文返回）", example = "wdt-secret-abc123")
	public String app_secret;

	@Schema(description = "店铺编码（trim；开启时经 queryShop 校验，不存在 → 422「店铺编码不存在」）", example = "SHOP-001")
	public String shop_no;
}
