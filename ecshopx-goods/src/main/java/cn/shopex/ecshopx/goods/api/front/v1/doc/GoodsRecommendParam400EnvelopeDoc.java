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
 * 仅 OpenAPI 文档；推荐匹配 BadRequest 嵌入 400 信封（scene 非法 DISPLAY_SETTING_INVALID / item_ids 非法 ITEM_IDS_INVALID；i18n 文案缺省中文）。
 */
@Schema(name = "GoodsRecommendParam400Envelope")
public class GoodsRecommendParam400EnvelopeDoc {

	@Schema(description = "嵌入 400 data（BadRequest + DINGO_400 → HTTP 200，无 code 键）")
	public GoodsRecommendParam400Data data;

	@Schema(name = "GoodsRecommendParam400Data")
	public static class GoodsRecommendParam400Data {

		@Schema(description = "错误文案（推荐展示设置不符合要求 / 商品 ID 无效）", example = "商品 ID 无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 400", example = "400")
		public Integer status_code;
	}
}
