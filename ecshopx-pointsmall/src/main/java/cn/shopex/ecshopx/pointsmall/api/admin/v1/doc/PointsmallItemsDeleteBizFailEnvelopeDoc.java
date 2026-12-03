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
 * 仅 OpenAPI 文档；删除商品业务失败信封（HTTP 仍 200）：
 * PointsmallItemsDeleteService.deleteByItemId:54-97 —— 商品查无/company_id 不符/item_id null →
 * ResourceException「删除商品信息有误」，经 GlobalExceptionHandler DINGO → {@code {"data":{message,status_code:422}}}。
 * （服务层 itemId<1 的「商品id不能为空」被控制器前置校验拦截，实际不可达。）
 */
@Schema(
		name = "PointsmallItemsDeleteBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsDeleteBizFailDataDoc data;

	@Schema(name = "PointsmallItemsDeleteBizFailData")
	public static class PointsmallItemsDeleteBizFailDataDoc {

		@Schema(description = "错误文案，固定「删除商品信息有误」（查无/公司不符）", example = "删除商品信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}