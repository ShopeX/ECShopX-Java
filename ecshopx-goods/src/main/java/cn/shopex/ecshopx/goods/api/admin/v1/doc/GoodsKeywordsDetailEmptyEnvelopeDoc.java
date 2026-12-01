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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；关键词详情空列表成功信封（标准 ApiResult，ItemsController.getKeyWordsDetail）。
 * 证据：{@code GoodsKeywordsQueryService.getInfoById} 未命中/他公司/公司为空 → null →
 * 控制器返回 ApiResult.ok(Collections.emptyList())——data 固定 []（HTTP 200，不报错）。
 */
@Schema(
		name = "GoodsKeywordsDetailEmptyEnvelope",
		description = "关键词详情空列表形态（id 未命中/他公司；HTTP 200，data=[]）")
public class GoodsKeywordsDetailEmptyEnvelopeDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "固定空数组 []", example = "[]")
	public List<Object> data;
}