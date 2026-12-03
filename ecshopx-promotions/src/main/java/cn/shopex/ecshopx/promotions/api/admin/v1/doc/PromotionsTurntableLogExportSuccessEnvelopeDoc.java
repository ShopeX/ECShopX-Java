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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大转盘活动日志导出成功信封（标准 ApiResult，TurntableController.exportLog）。
 * data 恒 1 键 status（Boolean true），语义为导出任务已受理：
 * **非 local profile → ASYNC Redis slow 队列**（EXPORT_FILE_JOB_LUCKDRAW_LOG，payload filter{activity_id,datapass_block}）；
 * **local profile → SYNC 当前请求内同步执行**（CSV 生成上传 + 导出完成日志，响应仍恒 status=true）。
 * supplierId：operator_id>0 且查有 supplier 操作员 → operator_id，否则 0。结果见导出记录列表。
 * GET 不触发 @ShopLog。@Activated(routeAlias="promotions.turntable.log.export")。
 */
@Schema(name = "PromotionsTurntableLogExportSuccessEnvelope")
public class PromotionsTurntableLogExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）", example = "")
	public PromotionsTurntableLogExportDataDoc data;

}
