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
 * 仅 OpenAPI 文档；商品审核成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ItemsController.auditItems）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ItemsAuditUpdateService.auditItems}：UPDATE items 的 audit_status/audit_reason/updated
 * （company_id + goods_id 分支条件，**无行数检查**）+ 搜索索引异步 upsert 扇出；
 * controller 另写操作员日志（operatorLogsWriteService.addLogs，operator_name=商品审核）。
 * 本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult（见 GoodsItemsAuditPlainFailEnvelope）。
 * @Activated(routeAlias="goods.items.audit")。
 */
@Schema(name = "GoodsItemsAuditSuccessEnvelope")
public class GoodsItemsAuditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public GoodsItemsAuditDataDoc data;

	@Schema(name = "GoodsItemsAuditData")
	public static class GoodsItemsAuditDataDoc {

		@Schema(description = "操作是否成功（固定 true；无匹配行也返回 true）", example = "true")
		public Boolean status;
	}
}