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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存分组商品业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：BadRequestException（嵌入 422）经控制器局部 @ExceptionHandler → {"data":{message,status_code:422}}；
 * ResourceException 经 {@code GoodsAdminV1ExceptionAdvice}（HIGHEST_PRECEDENCE）→ 同形态（无真实 400/422）。
 * 文案：商品ID不能为空（rel_goods_ids 键缺省/null/空白串/空集合）；区域ID不能为空（regionauth_id 缺失/null/空白/非数字）；
 * group_id错误（非数字/不存在/他公司）；分组创建失败，请稍后重试（插入行数≠1/无自增 ID）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsGroupItemSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422）")
public class GoodsGroupItemSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsGroupItemSaveBizFailDataDoc data;

	@Schema(name = "GoodsGroupItemSaveBizFailData")
	public static class GoodsGroupItemSaveBizFailDataDoc {

		@Schema(
				description = "错误文案：商品ID不能为空 / 区域ID不能为空 / group_id错误 / 分组创建失败，请稍后重试",
				example = "商品ID不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}