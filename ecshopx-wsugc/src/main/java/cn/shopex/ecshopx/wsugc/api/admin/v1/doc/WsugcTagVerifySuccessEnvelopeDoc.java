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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核标签成功信封（标准 ApiResult）。
 * 副作用：UPDATE tag（守卫通过后，含 manual_verify_time）+ 操作日志（失败忽略）；无事务注解、无积分/消息联动。
 * **无 @Activated**；POST 触发类级 @ShopLog；类级 DINGO/DINGO_422。
 */
@Schema(name = "WsugcTagVerifySuccessEnvelope")
public class WsugcTagVerifySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 5 键）")
	public WsugcTagVerifyDataDoc data;
}
