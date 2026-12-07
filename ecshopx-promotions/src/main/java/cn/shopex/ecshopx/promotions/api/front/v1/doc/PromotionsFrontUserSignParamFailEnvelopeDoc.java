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
 * 仅 OpenAPI 文档；用户签到**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>唯一可证文案：**签到规则 reward_text 配置无效**（服务内硬编码），四种触发：
 * reward_text 空白、非法 JSON、解析结果为 null、数组元素不是对象。
 *
 * <p>**注意事务**：方法为 {@code @Transactional(rollbackFor = Exception.class)}，
 * 该失败会**回滚已写入的签到记录**，用户可重试。
 */
@Schema(
		name = "PromotionsFrontUserSignParamFailEnvelope",
		description = "用户签到参数失败信封（HTTP 200，data.status_code=400）")
public class PromotionsFrontUserSignParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontUserSignParamFailDataDoc data;

	@Schema(name = "PromotionsFrontUserSignParamFailData")
	public static class PromotionsFrontUserSignParamFailDataDoc {

		@Schema(description = "错误文案，固定「签到规则 reward_text 配置无效」", example = "签到规则 reward_text 配置无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}