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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取入驻信息真实 HTTP 400 plain 信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：query distributor_id 经 {@code @RequestParam Long} 绑定，非数字/超 Long 范围 →
 * MethodArgumentTypeMismatchException → {@code GlobalExceptionHandler} 类型不匹配分支 →
 * 真实 400 {code:400,msg:"参数类型错误: distributor_id"}（先于方法体执行）。
 */
@Schema(
		name = "HfpayEnterapplyApplyPlainFailEnvelope",
		description = "真实 HTTP 400 标准 ApiResult（无 data；query distributor_id 绑定失败）")
public class HfpayEnterapplyApplyPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数类型错误", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数类型错误: {name}）", example = "参数类型错误: distributor_id")
	public String msg;
}