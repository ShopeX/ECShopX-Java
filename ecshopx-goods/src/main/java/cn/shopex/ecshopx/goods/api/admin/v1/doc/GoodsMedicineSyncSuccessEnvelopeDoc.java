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
 * 仅 OpenAPI 文档；同步药品成功信封（标准 ApiResult，ItemsController.syncMedicine）。
 * data 固定 {status:true}。
 * 副作用（无批量事务，逐 SKU 派发后批量更新）：派发 MedicineSubmitAuditPayload 提交审核事件（异步）
 * + UPDATE items_medicine.audit_status=1（待审核）+ updated（item_type=normal 行）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsMedicineSyncSuccessEnvelope")
public class GoodsMedicineSyncSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "同步结果")
	public GoodsMedicineSyncDataDoc data;

	@Schema(name = "GoodsMedicineSyncData")
	public static class GoodsMedicineSyncDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}