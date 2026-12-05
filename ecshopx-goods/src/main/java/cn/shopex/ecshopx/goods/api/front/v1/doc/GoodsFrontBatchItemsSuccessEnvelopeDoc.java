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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量商品基础信息成功信封（标准 ApiResult，**data 为行数组**；空/全非法 item_ids → []）。
 * item_ids CSV：PHP intval 语义（Long 失败回退 Double 截断；≤0 忽略；去重保序）。类级 @FrontNoAuth 公开。只读。
 */
@Schema(name = "GoodsFrontBatchItemsSuccessEnvelope")
public class GoodsFrontBatchItemsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = GoodsFrontBatchItemRowDoc.class))
	public java.util.List<Object> data;
}
