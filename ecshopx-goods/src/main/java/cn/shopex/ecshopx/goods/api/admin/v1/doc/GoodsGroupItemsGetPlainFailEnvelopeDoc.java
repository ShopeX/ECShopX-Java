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
 * 仅 OpenAPI 文档；查询分组商品真实 HTTP 400 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：group_id/page/pageSize 为绑定数值参数，非数字 → MethodArgumentTypeMismatchException，
 * {@code GlobalExceptionHandler.handleTypeMismatch} 无 Dingo 分支 → 真实 400 {code:400,msg:"参数类型错误: {name}"}。
 * 注意：BadRequestException 由控制器本地 @ExceptionHandler 接管（HTTP 200 + Dingo 嵌入 422，见 CompanysBizFailEnvelope），不走本形态。
 */
@Schema(
		name = "GoodsGroupItemsGetPlainFailEnvelope",
		description = "真实 HTTP 400 标准 ApiResult（无 data；参数类型错误）")
public class GoodsGroupItemsGetPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数类型错误: group_id / 参数类型错误: page / 参数类型错误: pageSize）", example = "参数类型错误: group_id")
	public String msg;
}