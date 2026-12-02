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

/**
 * 仅 OpenAPI 文档；商品标签详情成功信封（标准 ApiResult，ItemsTagsController.getTagsInfo，ApiResult&lt;Object&gt;）。
 * 证据：{@code ItemsTagsQueryService.getTagInfoByTagId}——selectById 命中且 company_id 一致 → data 为标签行（见 GoodsTagsDetailRow）。
 * 行不存在/他公司/公司为空/tag_id 回落 0 → 空形态（见 GoodsTagsDetailEmptyEnvelope，data=[]）。
 */
@Schema(name = "GoodsTagsDetailSuccessEnvelope")
public class GoodsTagsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签详情行（主表原值；无富化/多语言覆盖）")
	public GoodsTagsDetailRowDoc data;
}