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
 * 仅 OpenAPI 文档；转赠权益请求体（RightsController.transferRights，merged=query/form+body，body 覆盖）。仅读 4 键：
 * rights_id（**必填**：null/Number 0/空白/字符串 "0" → 控制器直写嵌入 412「权益id必填」；
 * 非数字 → ResourceException「rights_id={值}的权益不存在」嵌入 422；查无同文案；公司不符 → 422「权益不存在」）；
 * transfer_mobile（**实际必填**：trim 空白/\"0\" → 412「请填写转让手机号」；公司内非会员 → 412「当前转让手机号不是会员」）；
 * mobile（可选，**通常被忽略**：该会员有权益行〔end_time ASC 首条〕时用其解密手机号记日志，仅无行时回退本值）；
 * remark（可选，String.valueOf 原样〔不 trim〕入转赠日志）。
 * 权益 user_id null/0 → 412「请填写手机号」。
 */
@Schema(name = "OrdersRightsTransferBody")
public class OrdersRightsTransferBodyDoc {

	@Schema(description = "权益 ID（**必填**；null/0/空白 → 嵌入 412「权益id必填」；非数字/查无 → 嵌入 422「rights_id={值}的权益不存在」；"
			+ "公司不符 → 422「权益不存在」；权益 user_id null/0 → 412「请填写手机号」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object rights_id;

	@Schema(description = "转让目标手机号（**实际必填**；trim 空白/\"0\" → 嵌入 412「请填写转让手机号」；公司内非会员 → 412「当前转让手机号不是会员」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13900139000")
	public Object transfer_mobile;

	@Schema(description = "原会员手机号（可选；**通常被忽略**——该会员有权益行时用 end_time ASC 首条的解密手机号记日志，仅无行时回退本值）",
			example = "13800138000")
	public Object mobile;

	@Schema(description = "操作备注（可选；String.valueOf 原样不 trim，入转赠日志）", example = "客户申请转让")
	public Object remark;
}