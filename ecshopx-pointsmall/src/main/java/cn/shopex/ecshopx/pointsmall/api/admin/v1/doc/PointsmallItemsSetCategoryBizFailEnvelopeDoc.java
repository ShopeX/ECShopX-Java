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
 * 仅 OpenAPI 文档；更新商品分类业务失败信封（HTTP 仍 200）：
 * BadRequest「请选择商品和分类的数据」→ 控制器局部 @ExceptionHandler；
 * Resource「商品关联分类出错，请检查后重试」（插入 0 行/持久化异常，事务回滚）→ GlobalExceptionHandler DINGO。
 * 均 {@code {"data":{message,status_code:422}}}。
 */
@Schema(
		name = "PointsmallItemsSetCategoryBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsSetCategoryBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsSetCategoryBizFailDataDoc data;

	@Schema(name = "PointsmallItemsSetCategoryBizFailData")
	public static class PointsmallItemsSetCategoryBizFailDataDoc {

		@Schema(description = "错误文案：请选择商品和分类的数据 / 商品关联分类出错，请检查后重试",
				example = "请选择商品和分类的数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}