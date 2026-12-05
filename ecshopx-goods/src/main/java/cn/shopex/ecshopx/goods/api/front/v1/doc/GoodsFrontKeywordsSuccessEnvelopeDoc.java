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
 * 仅 OpenAPI 文档；店铺热门关键词成功信封（标准 ApiResult）。listByShopForWxapp：店铺无命中且 distributor_id≠0 → 回落平台（0）重查；content 为 list.content 字符串投影。
 * distributor_id 含小数点/非数字 → BadRequest 参数错误.（embedded 422）；类级 @FrontNoAuth 公开。只读。
 */
@Schema(name = "GoodsFrontKeywordsSuccessEnvelope")
public class GoodsFrontKeywordsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关键词 data（3 固定键）")
	public GoodsFrontKeywordsData data;

	@Schema(name = "GoodsFrontKeywordsData", description = "关键词集合")
	public static class GoodsFrontKeywordsData {

		@Schema(description = "命中总数", example = "1")
		public Long total_count;

		@Schema(description = "关键词行（4 键；id ASC；无 → []）")
		public java.util.List<GoodsFrontKeywordRowDoc> list;

		@Schema(description = "关键词字符串数组（list.content 投影；null → 空串）", example = "[\"口罩\"]")
		public java.util.List<String> content;
	}
}
