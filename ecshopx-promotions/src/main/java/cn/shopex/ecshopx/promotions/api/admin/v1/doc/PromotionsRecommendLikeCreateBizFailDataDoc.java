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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加猜你喜欢业务失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsRecommendLikeCreateBizFailData")
public class PromotionsRecommendLikeCreateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码中文）：请选择商品（items 缺失/空）/ items必须是数组 / 商品数据格式错误（元素非对象）/"
			+ " 商品id不能为空（item_id 缺失/非法）/ 排序不能为空（sort 缺失）/ 排序格式错误（sort 非整数）/"
			+ " 不能超过30件商品（既有非本次商品数+本次行数>30）",
			example = "不能超过30件商品")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}