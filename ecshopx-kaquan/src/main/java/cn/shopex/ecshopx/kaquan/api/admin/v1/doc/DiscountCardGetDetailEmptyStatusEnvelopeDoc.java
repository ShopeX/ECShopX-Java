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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；获取卡券明细**空结果兜底**信封（标准 ApiResult）。
 * 证据：控制器在 loadDetailForAdmin 返回 null/空 Map 时走 data={status:原结果或{}} 分支。
 * 当前实现查无卡券即抛 ResourceException（该优惠券已失效 → 包装 422），不会返回空 Map，
 * 故此形态为防御性兜底（仅未来实现变化时可达）。
 */
@Schema(
		name = "DiscountCardGetDetailEmptyStatusEnvelope",
		description = "空结果兜底（data={status:{}}；当前实现查无即抛错，此形态为防御性分支）")
public class DiscountCardGetDetailEmptyStatusEnvelopeDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "兜底数据")
	public DiscountCardGetDetailEmptyStatusDataDoc data;

	@Schema(name = "DiscountCardGetDetailEmptyStatusData")
	public static class DiscountCardGetDetailEmptyStatusDataDoc {

		@Schema(description = "原结果 Map；当前实现恒空对象 {}", example = "{}")
		public Map<String, Object> status;
	}
}