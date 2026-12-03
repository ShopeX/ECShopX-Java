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
 * 仅 OpenAPI 文档；积分调整请求体（PointMemberController.adjustment，JSON CT → merged=query+body 覆盖，否则仅 body）。
 * 仅读 3 键（均必填，PointMemberManualAdjustmentService.adjust:43-103）：
 * user_id（null/空白/非数字/≤0 → 422「会员ID必填」）；
 * adjustment_type（trim 须 plus/reduce，否则 422「调整类型必填」）；
 * point（null/空白/非整数/负数 → 422「积分必填」；>9999999 → 422「可调整积分最大为9999999」；
 * 会员校验后 ≤0 → 422「积分必填」〔Resource〕）。
 * **仅 admin 会话**（operator_type≠admin → Forbidden「请使用超级管理员调整积分」→ HTTP 200 嵌入 403）；
 * 会员 user_id/mobile 查无 → 422「未查询到相关会员信息」。
 */
@Schema(name = "PointAdjustmentBody")
public class PointAdjustmentBodyDoc {

	@Schema(description = "会员用户 ID（**必填**；null/空白/非数字/≤0 → 嵌入 422「会员ID必填」；会员查无/无手机号 → 422「未查询到相关会员信息」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object user_id;

	@Schema(description = "调整类型（**必填**；trim 后须 plus 增加 / reduce 扣减，否则嵌入 422「调整类型必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"plus", "reduce"}, example = "plus")
	public Object adjustment_type;

	@Schema(description = "调整积分（**必填正整数**；null/空白/非整数/负数/0 → 嵌入 422「积分必填」；>9999999 → 422「可调整积分最大为9999999」；"
			+ "reduce 余额不足 → 422「积分不足」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
	public Object point;
}