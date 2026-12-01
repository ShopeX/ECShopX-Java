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
 * 仅 OpenAPI 文档；保存商品搜索同义词组成功信封（标准 ApiResult，SearchSynonymController.replace）。
 * 证据：控制器 data={id,group_key,words}（replaceGroup 返回视图，words 为规范化后解码词列表）。
 * 副作用：goods_search_synonym 按 company_id+group_key upsert + 公司缓存失效 + ES 同义词热更新；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "SearchSynonymSaveSuccessEnvelope")
public class SearchSynonymSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后的同义词组")
	public SearchSynonymSaveDataDoc data;

	@Schema(name = "SearchSynonymSaveData")
	public static class SearchSynonymSaveDataDoc {

		@Schema(description = "同义词组 ID（新建为自增 ID）", example = "1")
		public Long id;

		@Schema(description = "分组键（trim 后）", example = "口罩")
		public String group_key;

		@Schema(description = "同义词列表（trim/去重/跳空白规范化后）", example = "[\"口罩\",\"面罩\"]")
		public List<String> words;
	}
}