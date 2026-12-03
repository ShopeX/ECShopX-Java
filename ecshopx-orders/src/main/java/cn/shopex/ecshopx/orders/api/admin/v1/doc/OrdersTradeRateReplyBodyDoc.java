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
 * 仅 OpenAPI 文档；回复评价请求体（TradeRateController.replyTradeRate，merged=query/form+body，body 覆盖）。仅读 2 键（均必填）：
 * content（trim 后非空白，否则 BadRequest「回复必填」→ 嵌入 422；存储 trim 值，content_len=UTF-8 字节数）；
 * rate_id（null/空白 → BadRequest「评价ID异常」；parseLongOrNull 失败〔非数字/小数〕→ 同文案）。
 * 校验顺序：content → rate_id → JWT company_id（401）→ JWT operator_id（缺失/非数字 → BadRequest「操作员信息异常」）。
 */
@Schema(name = "OrdersTradeRateReplyBody")
public class OrdersTradeRateReplyBodyDoc {

	@Schema(description = "回复内容（**必填**；trim 后非空白，否则嵌入 422「回复必填」；存储 trim 值）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "感谢支持")
	public Object content;

	@Schema(description = "评价 ID（**必填**；null/空白/非数字 → 嵌入 422「评价ID异常」；须本公司存在否则嵌入 422「未查询到更新数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object rate_id;
}