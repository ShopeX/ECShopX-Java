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
 * 仅 OpenAPI 文档；搜索商品业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsSeckillSearchItemsBizFailData")
public class PromotionsSeckillSearchItemsBizFailDataDoc {

	@Schema(description = "错误文案：获取商品列表出错.（page/pageSize 缺失/非整数/page＜1，硬编码）/ 活动时间必填・活动时间格式不正确（三时间，复用 groups 文案）/"
			+ " 发布时间不能晚于开始时间 / 开始时间须早于结束时间",
			example = "获取商品列表出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}