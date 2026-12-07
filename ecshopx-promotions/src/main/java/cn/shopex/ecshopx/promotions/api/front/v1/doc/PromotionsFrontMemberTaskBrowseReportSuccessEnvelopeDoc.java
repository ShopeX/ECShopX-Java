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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；浏览任务进度上报成功信封（标准 ApiResult，promotions front
 * MemberTasksFrontController.browseReport）。
 *
 * <p>证据：控制器恒 {@code Map.of("accepted", true)} —— data 恒 1 键 **accepted=true（布尔）**，
 * **与是否真的完成任务无关**（参数不合格、任务不在进行中、页面/停留时长不匹配、已完成等
 * 全部静默 return，仍返回 true）。
 *
 * <p>**副作用（条件写，@Transactional）**：命中规则且未完成时 INSERT 任务完成记录 +
 * INSERT 奖励发放流水（status=pending）并立即触发发放（发券/加积分）。
 */
@Schema(name = "PromotionsFrontMemberTaskBrowseReportSuccessEnvelope")
public class PromotionsFrontMemberTaskBrowseReportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontMemberTaskBrowseReportDataDoc data;

	@Schema(name = "PromotionsFrontMemberTaskBrowseReportData")
	public static class PromotionsFrontMemberTaskBrowseReportDataDoc {

		@Schema(description = "恒布尔 true（**仅表示上报被接收，不代表任务已完成**）", example = "true")
		public Boolean accepted;
	}
}