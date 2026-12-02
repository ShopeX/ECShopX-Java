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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；卡券推送至微信请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.uploadToWechatCard} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code DiscountCardUploadWechatFacadeService.parseCardIdsFromMerged}：**仅读取 card_ids**，其余键不读取。
 * card_ids 接受数组/JSON 数组串/逗号分隔串/单个数值；元素 long 柔性解析仅 >0 保留；
 * 解析后为空 → BadRequest「请选择要同步至微信的卡券」→ 专属 Advice 包装 HTTP 200 {data:{message,status_code:422}}（无 errors 键）。
 * company_id 与 authorizer_appid 取 JWT（appid 可空——异步任务仍入队，接口立即返回成功）。
 */
@Schema(
		name = "DiscountCardUploadWechatBody",
		description = "卡券推送至微信入参（仅 card_ids 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class DiscountCardUploadWechatBodyDoc {

	@Schema(
			description =
					"待同步卡券 ID 列表（必填；数组/JSON 数组串/逗号分隔串/单个数值均可；元素 long 柔性解析仅 >0 保留；"
							+ "解析后为空 → 包装 422「请选择要同步至微信的卡券」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2]")
	public Object card_ids;
}