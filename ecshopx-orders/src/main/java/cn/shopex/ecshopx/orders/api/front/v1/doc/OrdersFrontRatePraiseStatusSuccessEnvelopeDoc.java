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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 点赞状态成功信封（标准 ApiResult，front WxappTradeRateController.ratePraiseStatus）。
 * 证据：WxappTradeRatePraiseStatusService.ratePraiseStatus —— data 恒 1 键 list：
 * **动态键 Map**（键为 rate_ids 数组元素规范化字符串——整数元素 String.valueOf(long)，文本元素原样；保持入参顺序），
 * 值恒 1 键 {praise_status}（布尔，Redis ratePraiseUser:{company}:{rate}[user] 判定，同点赞验证端点）。
 * 真实样例见 example：{"1":{"praise_status":true},"2":{"praise_status":false}}。
 * 副作用：无（只读 Redis）。
 */
@Schema(name = "OrdersFrontRatePraiseStatusSuccessEnvelope")
public class OrdersFrontRatePraiseStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞状态集合（恒 1 键）")
	public OrdersFrontRatePraiseStatusDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseStatusData")
	public static class OrdersFrontRatePraiseStatusDataDoc {

		@Schema(
				description = "动态键 Map：键=rate_ids 元素规范化字符串（整数 String.valueOf(long)，文本原样，保持入参顺序），"
						+ "值恒 {praise_status}（布尔）。样例：{\"1\":{\"praise_status\":true},\"2\":{\"praise_status\":false}}",
				example = "{\"1\":{\"praise_status\":true},\"2\":{\"praise_status\":false}}")
		public Object list;
	}
}