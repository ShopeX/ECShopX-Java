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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；转赠权益成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * RightsController.transferRights:743）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用（RightsAdminTransferRightsService.transferRights:105-132）：INSERT rights_transfer_logs
 * （rights_id/user_id/transfer_user_id/mobile〔解密原会员手机号〕/transfer_mobile/company_id/remark/created/updated）
 * + UPDATE rights SET mobile=转让手机号明文・user_id=转让会员・updated（0 行 → 422「权益不存在」；≠1 行 → 422「更新权益失败」）。
 * **无 @Transactional**（日志插入后 UPDATE 失败不回滚日志）。@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="order.rights.transfer")。
 */
@Schema(name = "OrdersRightsTransferSuccessEnvelope")
public class OrdersRightsTransferSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "转赠结果（恒 1 键）")
	public OrdersRightsTransferDataDoc data;

	@Schema(name = "OrdersRightsTransferData")
	public static class OrdersRightsTransferDataDoc {

		@Schema(description = "固定布尔 true（转赠完成）", example = "true")
		public Boolean status;
	}
}