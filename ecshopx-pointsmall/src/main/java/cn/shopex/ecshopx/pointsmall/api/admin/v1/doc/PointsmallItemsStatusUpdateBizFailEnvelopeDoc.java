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
 * 仅 OpenAPI 文档；设置商品状态业务失败信封（HTTP 仍 200）：
 * BadRequest → 控制器局部 @ExceptionHandler（ItemsController:115-129，本端点无 fieldErrors）→
 * {@code {"data":{message,status_code:422}}}。
 * message：未指定商品 / items 格式错误 / 商品id必填 / 状态必填,且必须是 onsale 或 instock （尾部空格原文）。
 */
@Schema(
		name = "PointsmallItemsStatusUpdateBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsStatusUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsStatusUpdateBizFailDataDoc data;

	@Schema(name = "PointsmallItemsStatusUpdateBizFailData")
	public static class PointsmallItemsStatusUpdateBizFailDataDoc {

		@Schema(description = "错误文案：未指定商品 / items 格式错误 / 商品id必填 / 状态必填,且必须是 onsale 或 instock ",
				example = "未指定商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}