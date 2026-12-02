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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改卡券库存参数校验失败包装信封（**HTTP 仍 200**）。
 * 证据：控制器前置校验（quantity 可解析 long 且 <0）与服务层（type 非 increase/reduce；quantity=Long.MIN_VALUE）
 * 抛 BadRequestException（无 fieldErrors）；经 {@code DiscountCardControllerExceptionAdvice}
 * （HIGHEST_PRECEDENCE，仅处理 BadRequest）→ {"data":{message,status_code:422}}（**无 errors 键**）。
 * 文案：「type 仅支持 increase 或 reduce」/「修改库存出错,请输入大于0的整数」。
 */
@Schema(
		name = "DiscountCardStoreUpdateValidationFail",
		description = "参数校验失败包装信封（HTTP 200，data.status_code=422；专属 Advice；无 errors 键）")
public class DiscountCardStoreUpdateValidationFailDoc {

	@Schema(description = "错误详情")
	public DiscountCardStoreUpdateValidationFailDataDoc data;

	@Schema(name = "DiscountCardStoreUpdateValidationFailData")
	public static class DiscountCardStoreUpdateValidationFailDataDoc {

		@Schema(
				description = "错误文案：type 仅支持 increase 或 reduce / 修改库存出错,请输入大于0的整数",
				example = "type 仅支持 increase 或 reduce")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}