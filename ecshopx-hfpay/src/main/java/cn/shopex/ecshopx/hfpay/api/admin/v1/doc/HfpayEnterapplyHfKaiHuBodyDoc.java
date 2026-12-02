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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企业个体户开户请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code HfpayEnterapplyController.hfKaiHu}：{@code HfpayHfFileRequestMergeService.merge}
 * （query/form 每键首值 + JSON body 非 null 键覆盖）；company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）。
 * **仅读取 distributor_id**：{@code HfpayEnterapplyKaiHuService.parseDistributorId}——null/空白 → 包装 422「缺少 distributor_id」；
 * 非数字 → 包装 422「distributor_id 格式错误」；数字（含 0/负数，无正数校验）→ 按 company_id+distributor_id 查已保存资质行。
 * 其余键不读取（开户 payload 全部取自已保存的 hfpay_enterapply 行与汇付配置）。
 */
@Schema(
		name = "HfpayEnterapplyHfKaiHuBody",
		description = "企业个体户开户入参（仅 distributor_id 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class HfpayEnterapplyHfKaiHuBodyDoc {

	@Schema(
			description =
					"店铺 ID（必填；数字串/数字；null/空白 → 包装 422「缺少 distributor_id」；非数字 → 包装 422「distributor_id 格式错误」；"
							+ "无正数校验；按 company_id+distributor_id 查已保存资质行，无行 → 包装 422「请先提交资质信息」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object distributor_id;
}