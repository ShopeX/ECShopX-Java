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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加店铺关联店铺商品成功信封（**标准 ApiResult**，{@code ApiResult.ok({status,res})}，
 * DistributorController:1979-1980）。data 恒 2 键 status（Boolean，{@code SaveDistributorItemsResult.status} 恒 true）
 * + res（Object，null → true；队列异步恒 true，同步为 runAllPagesSync 结果）。
 * 副作用（{@code DistributorItemsSaveOrchestratorImpl.save}）：按店铺逐一分页添加关联商品（≥5 店铺或 ≥5 商品 → 队列异步首页；否则同步全页）；
 * 跳过不存在/已删除店铺；成功后写操作日志（log_type=operator）。
 */
@Schema(name = "DistributionItemsSaveSuccessEnvelope")
public class DistributionItemsSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "添加结果（status + res 两键）")
	public DistributionItemsSaveDataDoc data;

	@Schema(name = "DistributionItemsSaveData")
	public static class DistributionItemsSaveDataDoc {

		@Schema(description = "固定 true（Boolean）", example = "true")
		public Boolean status;

		@Schema(description = "执行结果（null → true；队列异步恒 true，同步为分页添加结果）", example = "true")
		public Object res;
	}
}