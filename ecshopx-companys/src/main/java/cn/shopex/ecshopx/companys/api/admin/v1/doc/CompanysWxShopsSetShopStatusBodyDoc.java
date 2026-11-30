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
 * 仅 OpenAPI 文档；设置门店状态请求体（{@code @FlexibleBody Map}，query 首个非空白值 + body 覆盖）。
 * 证据：{@code ShopsController.setShopStatus}（:1090-1102）仅读 wx_shop_id/status 两键 →
 * {@code WxShopsSetShopStatusService.setShopStatus}（:45-83）：
 * wx_shop_id 缺失类/非数值/≤0 → 嵌入 411「门店必选！」（:173-191）；
 * status 经 mapOpenOrCloseStatus（:157-171）：Boolean.FALSE/字符串 "false"（区分大小写）→ false，
 * Boolean.TRUE/"true" → true，其余原样；写库时 null/Boolean/Number 原样绑定，
 * 其他字符串按 MySQL 8 CAST(串 AS SIGNED) 规则取前缀整数（空白/符号/数字前缀/空数字段归 0/溢出饱和，(int) 截断），
 * 其余类型原样绑定（:71-80）。**status 缺失（null）会把 is_open 置 null**。其余键忽略。
 */
@Schema(
		name = "CompanysWxShopsSetShopStatusBody",
		description = "设置门店状态请求体（仅 wx_shop_id/status 两键生效；wx_shop_id 必填；"
				+ "query 与 body 同名键 body 优先；其余键忽略）")
public class CompanysWxShopsSetShopStatusBodyDoc {

	@Schema(
			description = "微信门店自增 id（**必填**；缺失类/非数值/≤0 → HTTP 200 + data.status_code=411 门店必选！）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "101")
	public Object wx_shop_id;

	@Schema(
			description = "营业状态（可选；true/\"true\" → 营业，false/\"false\" → 停业（字符串区分大小写）；"
					+ "数值原样写入；其他字符串按 MySQL CAST AS SIGNED 前缀整数规则（\"1abc\" → 1、\"abc\" → 0）；"
					+ "**缺失/null → is_open 置 null**）",
			example = "true")
	public Object status;
}