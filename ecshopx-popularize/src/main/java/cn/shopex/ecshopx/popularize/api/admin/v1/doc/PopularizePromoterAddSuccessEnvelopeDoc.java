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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；指定顶级推广员成功信封（**标准 ApiResult**，PromoterController.addPromoter:141）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PromoterChangePromoterService.changePromoter @Transactional，force=true 跳过门槛校验）：
 * 查无 promoter 行则 INSERT（含 inviter pid）+ UPDATE is_promoter=1/disabled=0 + 等级升级触发；
 * **非 OEM 模式已有上级（pid truthy）→ relRemove 解除上级关系（顶级化）**；
 * 已是推广员 → 422「该用户已经是推广员」；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="popularize.promoter.add")。
 */
@Schema(name = "PopularizePromoterAddSuccessEnvelope")
public class PopularizePromoterAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "指定结果（恒 1 键）")
	public PopularizePromoterAddDataDoc data;

	@Schema(name = "PopularizePromoterAddData")
	public static class PopularizePromoterAddDataDoc {

		@Schema(description = "固定布尔 true（已成为顶级推广员）", example = "true")
		public Boolean status;
	}
}