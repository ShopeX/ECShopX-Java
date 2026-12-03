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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；积分调整成功信封（**标准 ApiResult**，PointMemberController.adjustment:158）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PointMemberAddPointService.addPointForManualAdjustment @Transactional，journal_type=手动调整）：
 * 本地分支——point_member 加/减积分（reduce 余额不足 → 422「积分不足」）+ INSERT point_member_log
 * （point_desc=「管理员：{username}，手动调整积分，当前剩余积分：N」）+ 数云积分推送（开启时）；
 * **达摩 CRM 积分集成分支**（dm 开启且开放平台未启用）——第三方 changePoint 调用（失败 → 422 透传/「达摩CRM积分变更失败」），不动本地余额；
 * 开放平台积分优先分支跳过本地余额闸门（描述「剩余积分以数云端为准」）。@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="point.adjustment")。
 */
@Schema(name = "PointAdjustmentSuccessEnvelope")
public class PointAdjustmentSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "调整结果（恒 1 键）")
	public PointAdjustmentDataDoc data;

	@Schema(name = "PointAdjustmentData")
	public static class PointAdjustmentDataDoc {

		@Schema(description = "固定布尔 true（调整完成）", example = "true")
		public Boolean status;
	}
}