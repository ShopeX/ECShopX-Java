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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；点商城商品详情业务失败信封（**HTTP 仍 200**，控制器局部 @ExceptionHandler(ResourceException)：
 * 无 fieldErrors → {"data":{message,status_code:422}}）。
 * 唯一可证文案（PointsmallItemsFrontDetailServiceImpl）：商品不存在或者已下架 ——
 * goods_id 非正 Long/按 goods_id 查 approved 默认商品查无；path item_id 空白/非 Long/approved 查无。
 */
@Schema(
		name = "PointsmallFrontItemsDetailBizFailEnvelope",
		description = "商品详情业务失败信封（HTTP 200，data.status_code=422）")
public class PointsmallFrontItemsDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallFrontItemsDetailBizFailDataDoc data;

	@Schema(name = "PointsmallFrontItemsDetailBizFailData")
	public static class PointsmallFrontItemsDetailBizFailDataDoc {

		@Schema(description = "错误文案，固定 商品不存在或者已下架", example = "商品不存在或者已下架")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}