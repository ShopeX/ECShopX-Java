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
 * 仅 OpenAPI 文档；返利配置成功信封（标准 ApiResult，ItemsController.updateItemsRebateConf）。
 * data 固定 {status:true}（无匹配行 no-op 亦 true）。
 * 副作用（逐行，无批量事务）：UPDATE items.rebate_conf（行去除 item_id 后 JSON）+ rebate_type + updated
 * （按 item_id+company_id，无存在性校验）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsRebateConfSaveSuccessEnvelope")
public class GoodsRebateConfSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsRebateConfSaveDataDoc data;

	@Schema(name = "GoodsRebateConfSaveData")
	public static class GoodsRebateConfSaveDataDoc {

		@Schema(description = "固定 true（无匹配行亦 true）", example = "true")
		public Boolean status;
	}
}