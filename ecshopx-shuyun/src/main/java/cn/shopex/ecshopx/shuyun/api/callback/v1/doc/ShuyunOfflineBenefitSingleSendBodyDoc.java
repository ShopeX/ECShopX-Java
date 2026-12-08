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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；数云线下权益单笔发放回调请求体（**原始 JSON body**）。
 *
 * <p>必填三键：requestId（**幂等键**）、benefitId（须已登记）、customerId（单个客户）。
 * 与批量发放不同：**customerId 是标量**，且发放**同步执行**（sendBatchProcessor.process）。
 *
 * <p>同公司同 requestId 已存在时：若批次仍为 pending 会**再跑一次发放**，然后回放当前结果。
 *
 * <p>**整个 raw body 参与验签**。
 */
@Schema(
		name = "ShuyunOfflineBenefitSingleSendBody",
		description = "数云线下权益单笔发放 JSON（requestId + benefitId + customerId）")
public class ShuyunOfflineBenefitSingleSendBodyDoc {

	@Schema(description = "数云应用 ID（租户识别第二优先级，query appId 优先）", example = "sy-app-001")
	public String appId;

	@Schema(description = "平台编码（appId 缺失时按启用配置匹配；多条 → 403 AMBIGUOUS_PLAT_CODE）", example = "TMALL")
	public String platCode;

	@Schema(
			description = "限定门店列表（顶层无 platCode 时取首个非空 limitShops[].platCode）",
			example = "[{\"platCode\":\"TMALL\",\"shopCode\":\"S001\"}]")
	public List<Map<String, Object>> limitShops;

	@Schema(
			description = "请求 ID（**必填，幂等键**；同公司已存在该批次时回放结果，pending 批次会再执行一次发放）",
			example = "req-20261208-0002")
	public Object requestId;

	@Schema(
			description = "权益 ID（**必填**；须已在 shuyun_offline_benefit 登记，否则 422 benefit not found；"
					+ "无 appId/platCode 时用于影子反查公司）",
			example = "88")
	public Object benefitId;

	@Schema(description = "客户 ID（**必填标量**，非数组；trim 后不可为空）", example = "102")
	public Object customerId;

	@Schema(description = "发放备注（可选，写入批次 send_remark）", example = "门店周年庆")
	public String sendRemark;
}