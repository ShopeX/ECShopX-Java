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
 * 仅 OpenAPI 文档；活动文章删除参数失败信封（HTTP 仍 200）：
 * 路径 id 前导整数解析（^[-+]?\d+ 须从句首匹配）≤0 → BadRequest → 类级 DINGO_422 →
 * {"data":{message:"请选择文章",status_code:422}}（MessageSource 本地化）。删除 0 行不报错（success=false）。
 */
@Schema(name = "PromotionsActiveArticleDeleteBizFailEnvelope", description = "路径参数失败（HTTP 200，data.status_code=422）")
public class PromotionsActiveArticleDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsActiveArticleDeleteBizFailDataDoc data;

	@Schema(name = "PromotionsActiveArticleDeleteBizFailData")
	public static class PromotionsActiveArticleDeleteBizFailDataDoc {

		@Schema(description = "错误文案，固定「请选择文章」（随请求语言本地化）", example = "请选择文章")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
