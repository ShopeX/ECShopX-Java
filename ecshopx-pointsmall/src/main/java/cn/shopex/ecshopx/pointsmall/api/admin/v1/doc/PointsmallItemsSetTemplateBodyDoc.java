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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新商品运费模板请求体（ItemsController.setItemsTemplate:328，JSON CT → query+body 覆盖，否则 body 优先）。
 * 仅读 2 键（均必填）：templates_id（**1 ≤ 整数 ≤ Integer.MAX_VALUE**；null/空白/越界/非数字 → 422「请选择运费模板」）；
 * item_id（Number/数字串单值或非空集合；null/空白/空集合/非数字元素 → 422「请选择商品」）。
 * 服务层（PointsmallItemsTemplateWriteService.setItemsTemplate:42-68）：逐 item_id 查商品——查无 → 422「商品不存在」；
 * 公司不符 → 422「请确认您的商品信息后再提交.」；按 **default_item_id=item_id** 更新全部 SKU templates_id；
 * 持久化异常 → 422「运费模板更新失败，请稍后重试」。
 */
@Schema(name = "PointsmallItemsSetTemplateBody")
public class PointsmallItemsSetTemplateBodyDoc {

	@Schema(description = "运费模板 ID（**必填**；1 ≤ 整数 ≤ Integer.MAX_VALUE；违规 → 嵌入 422「请选择运费模板」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object templates_id;

	@Schema(description = "商品 ID（**必填**；Number/数字串单值或非空数组；违规 → 嵌入 422「请选择商品」；"
			+ "查无 → 422「商品不存在」；公司不符 → 422「请确认您的商品信息后再提交.」；按 default_item_id 更新全部 SKU）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[1]")
	public Object item_id;
}