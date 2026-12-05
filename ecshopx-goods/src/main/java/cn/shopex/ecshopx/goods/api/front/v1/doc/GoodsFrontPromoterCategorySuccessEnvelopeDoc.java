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
 * 仅 OpenAPI 文档；店铺推广分类成功信封（标准 ApiResult，data 树数组；无命中 []）。getWxappPromoterCategoryList：
 * 业务员多店维度解析（shop_user 维度 distributor_id_in / 跳过平台 JWT 合并）；**不写 is_show_front 过滤**；
 * is_main_category 1/true/yes 主类目（无回退产品模型逻辑）；非主无树 → 主类目重查（移除店铺过滤）；无 ECX-925 排序。类级 @FrontNoAuth 公开。只读。
 */
@Schema(name = "GoodsFrontPromoterCategorySuccessEnvelope")
public class GoodsFrontPromoterCategorySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsFrontPromoterCategoryNode"))
	public java.util.List<Object> data;
}
