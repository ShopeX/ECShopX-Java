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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；解绑设计师作品与商品的单行绑定入参。
 * 证据：{@code KujialeDesignerWorksUnbindItemService.unbind}（:46-114）逐行校验：
 * design_id/item_id 缺失或 null → errors「第n条数据缺少 design_id 或 item_id」；
 * item_id 须正整数（{@code parsePositiveLong}:169-204：整数 >0；整数值浮点；数字字符串 BigDecimal 正整数），否则「第n条数据的 item_id 格式错误」；
 * design_id trim 后空或 "0"（对象/数组视为空）→「第n条数据的 design_id 不能为空」。
 * 行级失败仅计入 fail_count/errors，HTTP 仍 200。
 */
@Schema(name = "KujialeUnbindItemBinding", description = "单行解绑入参（design_id + item_id）")
public class KujialeUnbindItemBindingDoc {

	@Schema(
			description = "作品 design_id（必填非空字符串；trim 后空或 \"0\" → 行级错误「design_id 不能为空」；对象/数组视为空）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "design-1")
	public String design_id;

	@Schema(
			description = "商品 ID（必填正整数：整数 >0 / 整数值浮点 / 数字字符串 BigDecimal 正整数；非法 → 行级错误「item_id 格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "7")
	public Object item_id;
}