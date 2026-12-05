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
 * 仅 OpenAPI 文档；商品收藏状态成功信封（标准 ApiResult）。方法级 @FrontAuth（claims.user_id 缺失/≤0 → 401）。
 * item_id 宽松解析（非法 → fav=0 不抛错）；WxappItemsFavStatusService.isFavorited 按 user_id+item_id 查收藏行。只读。
 */
@Schema(name = "GoodsFrontItemFavSuccessEnvelope")
public class GoodsFrontItemFavSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "收藏状态 data（恒 1 键）")
	public GoodsFrontItemFavData data;

	@Schema(name = "GoodsFrontItemFavData", description = "收藏状态")
	public static class GoodsFrontItemFavData {

		@Schema(description = "已收藏 1 / 未收藏 0（item_id 非法 → 恒 0；按 user_id+item_id 查 member_items_fav，**不筛 company_id**）", example = "1")
		public Integer fav;
	}
}
