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
 * 仅 OpenAPI 文档；删除关键词成功信封（标准 ApiResult，ItemsController.delKeywords）。
 * data 固定 {status:true}（幂等：id 不存在/他公司/前导数字 0 均 no-op 成功）。
 * 证据：{@code GoodsKeywordsWriteService.deleteByCompanyAndKeywordId}（事务）——
 * DELETE item_keywords WHERE company_id + id，无存在性校验。
 * 副作用：类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsKeywordsDeleteSuccessEnvelope")
public class GoodsKeywordsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public GoodsKeywordsDeleteDataDoc data;

	@Schema(name = "GoodsKeywordsDeleteData")
	public static class GoodsKeywordsDeleteDataDoc {

		@Schema(description = "固定 true（幂等：无匹配行亦 true）", example = "true")
		public Boolean status;
	}
}