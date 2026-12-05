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
 * 仅 OpenAPI 文档；wxapp 商品分类列表成功信封（标准 ApiResult，**data 为树数组**非分页对象；无命中 → []）。
 * 类级 @FrontNoAuth 公开；company 取拦截器属性。恒过滤 is_show_front=1；is_main_category 按产品模型/店铺解析（非主无树时主类目回退）；
 * only_top 真值 → 单层（parent_id=0+level 1，无 children 递归但白名单仍补空 children）；顶层无效 customize_page_id 归 0。只读。
 */
@Schema(name = "GoodsFrontCategoryListSuccessEnvelope")
public class GoodsFrontCategoryListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsFrontCategoryNode"))
	public java.util.List<Object> data;
}
