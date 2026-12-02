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
 * 仅 OpenAPI 文档；删除商品标签成功信封（标准 ApiResult，ItemsTagsController.deleteTag）。
 * data 固定 {status:true}（Map.of("status", true)）。
 * 幂等：tag_id 非数字/≤0 回落 0；行不存在/他公司/0 均不报错，仍返回成功。
 * 副作用（事务）：{@code ItemsTagsDeleteService.deleteTag}——items_rel_tags 关联计数>0 时先删关联，
 * 再删 items_tags 行（均按 company_id+tag_id 限定）；多语言分片不随删；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsTagsDeleteSuccessEnvelope")
public class GoodsTagsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public GoodsTagsDeleteDataDoc data;

	@Schema(name = "GoodsTagsDeleteData")
	public static class GoodsTagsDeleteDataDoc {

		@Schema(description = "固定 true（幂等：行不存在亦成功）", example = "true")
		public Boolean status;
	}
}