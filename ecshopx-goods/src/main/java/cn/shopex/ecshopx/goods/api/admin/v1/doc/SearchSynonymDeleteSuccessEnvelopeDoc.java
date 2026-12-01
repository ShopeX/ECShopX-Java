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
 * 仅 OpenAPI 文档；删除商品搜索同义词组成功信封（标准 ApiResult，SearchSynonymController.delete）。
 * data 固定 {status:true}。
 * 副作用：DELETE goods_search_synonym（company_id+id，行数 0 → 同义词组不存在）+ 公司缓存失效 + ES 同义词热更新
 * （IOException → 真实 500）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "SearchSynonymDeleteSuccessEnvelope")
public class SearchSynonymDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public SearchSynonymDeleteDataDoc data;

	@Schema(name = "SearchSynonymDeleteData")
	public static class SearchSynonymDeleteDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}