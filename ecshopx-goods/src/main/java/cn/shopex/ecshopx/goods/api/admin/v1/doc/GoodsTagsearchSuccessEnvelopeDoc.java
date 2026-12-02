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
 * 仅 OpenAPI 文档；按标签查商品成功信封（标准 ApiResult，ItemsTagsController.getItemIdsByTagids，ApiResult&lt;List&lt;String&gt;&gt;）。
 * 证据：{@code ItemsTagsQueryService.getItemIdsByTagIds} → {@code ItemsRelTagsRepository.listItemIdsByCompanyIdAndTagIds}
 * （items_rel_tags 按 company_id + tag_id eq/in，item_id 升序，LinkedHashSet 去重，null item_id 跳过）→ 逐 ID String.valueOf。
 * data 为商品 ID 字符串数组；tag_id 缺省/空/全无效（空白/0/非数字/≤0 跳过）→ 早退 data=[]（此时不读 JWT company_id）。
 */
@Schema(name = "GoodsTagsearchSuccessEnvelope")
public class GoodsTagsearchSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品 ID 字符串数组（item_id 升序去重；无命中/标签全无效 []）", example = "[\"101\",\"102\"]")
	public List<String> data;
}