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
 * 仅 OpenAPI 文档；商品搜索同义词列表成功信封（标准 ApiResult，SearchSynonymController.list）。
 * 证据：控制器将 {@code SearchSynonymService.list}（按公司缓存）的 SynonymGroupView 转为行 {id,group_key,words}；
 * words 为存储编码解码后的词列表（List&lt;String&gt;）。data 为数组（无分组/空公司 → []）。只读，无写库。
 */
@Schema(name = "SearchSynonymListSuccessEnvelope")
public class SearchSynonymListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "同义词组列表（无分组 []）")
	public List<SearchSynonymListRowDoc> data;

	@Schema(name = "SearchSynonymListRow", description = "同义词组行")
	public static class SearchSynonymListRowDoc {

		@Schema(description = "同义词组 ID", example = "1")
		public Long id;

		@Schema(description = "分组键", example = "口罩")
		public String group_key;

		@Schema(description = "同义词列表（存储编码解码后）", example = "[\"口罩\",\"面罩\"]")
		public List<String> words;
	}
}