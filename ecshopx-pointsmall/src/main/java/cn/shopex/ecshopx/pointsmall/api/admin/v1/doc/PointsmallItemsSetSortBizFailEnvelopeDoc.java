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
 * 仅 OpenAPI 文档；更新商品排序业务失败信封（HTTP 仍 200）：
 * BadRequest → 控制器局部 @ExceptionHandler；Resource → GlobalExceptionHandler DINGO。
 * 均 {@code {"data":{message,status_code:422}}}。
 * message：item_id 缺失或无效 / 请填写排序编号 / 请确认您的商品信息后再提交。（查无/公司不符）。
 */
@Schema(
		name = "PointsmallItemsSetSortBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsSetSortBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsSetSortBizFailDataDoc data;

	@Schema(name = "PointsmallItemsSetSortBizFailData")
	public static class PointsmallItemsSetSortBizFailDataDoc {

		@Schema(description = "错误文案：item_id 缺失或无效 / 请填写排序编号 / 请确认您的商品信息后再提交。",
				example = "请填写排序编号")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}