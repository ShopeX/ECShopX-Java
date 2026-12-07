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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成为推广员成功信封（标准 ApiResult，popularize front PromoterController.changePromoter）。
 * 证据：控制器恒返回 data={status:"true"}（**字符串**；服务返回的 {list:[{pid}]} 被丢弃）。
 * 副作用（@Transactional，PromoterChangePromoterService.changePromoter force=false）：
 * 资格校验（不满足 → 422 不满足条件）→ promoter 无行则 INSERT（inviter 挂 pid + 邀请人等级升级触发）→
 * UPDATE is_promoter=1/disabled=0 → 本人等级升级触发。
 */
@Schema(name = "PopularizeFrontChangePromoterSuccessEnvelope")
public class PopularizeFrontChangePromoterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizeFrontChangePromoterDataDoc data;

	@Schema(name = "PopularizeFrontChangePromoterData")
	public static class PopularizeFrontChangePromoterDataDoc {

		@Schema(description = "恒字符串 \"true\"", example = "true")
		public String status;
	}
}