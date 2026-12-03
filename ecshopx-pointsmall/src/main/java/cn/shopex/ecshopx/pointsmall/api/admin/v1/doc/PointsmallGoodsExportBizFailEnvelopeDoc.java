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
 * 仅 OpenAPI 文档；导出商品信息上下文失败信封（HTTP 仍 200）：
 * JWT company_id/operator_id 缺失/非数字 → BadRequestException「缺少企业或操作员上下文」，
 * 经 GlobalExceptionHandler（pointsmall 无包级 Advice，类级 DINGO_422）写出
 * {@code {"data":{message,status_code:422}}}（**非 401**）。
 */
@Schema(
		name = "PointsmallGoodsExportBizFailEnvelope",
		description = "上下文校验失败（HTTP 200，data.status_code=422）")
public class PointsmallGoodsExportBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallGoodsExportBizFailDataDoc data;

	@Schema(name = "PointsmallGoodsExportBizFailData")
	public static class PointsmallGoodsExportBizFailDataDoc {

		@Schema(description = "错误文案，固定「缺少企业或操作员上下文」", example = "缺少企业或操作员上下文")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}