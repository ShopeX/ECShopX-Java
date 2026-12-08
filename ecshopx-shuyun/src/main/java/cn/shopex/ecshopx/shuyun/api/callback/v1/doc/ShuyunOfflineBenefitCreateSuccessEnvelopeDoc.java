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

/**
 * 仅 OpenAPI 文档；数云线下权益创建**成功**信封（HTTP 200，键顺序 code/message/data）。
 *
 * <p>code 恒整数 10000，**message 恒空串**；data 仅 1 键 **benefitId**，
 * 其值是**本地券模板 card_id 的十进制字符串**（不是数云侧 ID）。
 *
 * <p>同公司同 benefitId 已存在时执行 UPDATE（幂等 upsert），仍返回同一 benefitId。
 */
@Schema(
		name = "ShuyunOfflineBenefitCreateSuccessEnvelope",
		description = "数云线下权益创建成功信封（HTTP 200；data.benefitId 为本地 card_id 字符串）")
public class ShuyunOfflineBenefitCreateSuccessEnvelopeDoc {

	@Schema(description = "结果码（整数，成功固定 10000）", example = "10000")
	public Integer code;

	@Schema(description = "说明文案（**成功恒空串**）", example = "")
	public String message;

	@Schema(description = "权益信息（恒 1 键）")
	public ShuyunOfflineBenefitCreateDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitCreateData", description = "新建/更新的权益标识")
	public static class ShuyunOfflineBenefitCreateDataDoc {

		@Schema(
				description = "权益 ID（**本地 kaquan_discount_cards.card_id 的字符串形式**）",
				example = "88")
		public String benefitId;
	}
}