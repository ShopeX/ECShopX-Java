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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成功信封（单键接口 GET /sub_approve/draw_limit，经 BsPaySubMerchantDrawCashConfigService 委托 adapay 实现），对应
 * {@code BsPaySubMerchantDrawCashConfigService.getDrawLimit}：
 * data 为 Redis 原始 JSON 透传——正常写入形态 {draw_limit:"分字符串"}；
 * 无键/空值/非法 JSON 为 []。
 */
@Schema(name = "BsPayDrawLimitGetSuccessEnvelope")
public class BsPayDrawLimitGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"Redis 原始 JSON 透传：正常为 {draw_limit}（分字符串，写入端元×100）；"
							+ "无键/空值/非法 JSON 为 []（见 example success-empty）",
			example = "{\"draw_limit\":\"10000\"}")
	public Object data;
}