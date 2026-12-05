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
 * 仅 OpenAPI 文档；wxapp 商品分类信息成功信封（标准 ApiResult，data 为单节点非数组）。
 * 失败（嵌入 422）：分类不存在 未获取到分类详情 / 子树建树为空 未获取到分类信息。类级 @FrontNoAuth 公开。只读。
 */
@Schema(name = "GoodsFrontCategoryInfoSuccessEnvelope")
public class GoodsFrontCategoryInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分类详情（9 固定键 + 条件 children 子树）")
	public GoodsFrontCategoryInfoNodeDoc data;
}
