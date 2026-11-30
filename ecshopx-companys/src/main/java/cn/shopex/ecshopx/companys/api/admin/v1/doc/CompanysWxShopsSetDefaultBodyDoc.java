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
 * 仅 OpenAPI 文档；设置默认门店请求体（{@code @FlexibleBody Map}，query 首个非空白值 + body 覆盖）。
 * 证据：{@code ShopsController.setDefaultShop}（:242-255）仅读 wx_shop_id 一键，
 * {@code parsePositiveWxShopIdOrThrow}（:668-686）：缺失类（null/false/空白/"0"/0/空容器）/
 * 非数值/≤0 → BadRequestException 嵌入 411「门店必选！」；其余键忽略。
 */
@Schema(
		name = "CompanysWxShopsSetDefaultBody",
		description = "设置默认门店请求体（仅 wx_shop_id 一键生效，其余键忽略；query 与 body 同名键 body 优先）")
public class CompanysWxShopsSetDefaultBodyDoc {

	@Schema(
			description = "微信门店自增 id（**必填**；缺失类/非数值/≤0 → HTTP 200 + data.status_code=411 门店必选！）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "101")
	public Object wx_shop_id;
}