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
 * 仅 OpenAPI 文档；斗拱回调成功响应（**裸 {"data":inner} 包装，非 ApiResult 信封**）。
 * inner 双形态：支付事件为 ["success"]；提现事件为 {success:true}（见 examples）。
 */
@Schema(name = "BsPayCallbackSuccessEnvelope")
public class BsPayCallbackSuccessEnvelopeDoc {

	@Schema(
			description = "处理结果：支付事件（pay.*）为 [\"success\"]；提现事件（withdraw.bspay）为 {success:true}",
			example = "[\"success\"]")
	public Object data;
}