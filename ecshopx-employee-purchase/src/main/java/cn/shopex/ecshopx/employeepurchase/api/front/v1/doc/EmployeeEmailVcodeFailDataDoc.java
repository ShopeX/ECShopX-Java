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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；邮箱验证码发送失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：收件邮箱格式不正确（空/多个 @/宽松正则不匹配）/ 企业不存在（后缀+过滤无企业）/ 请选择其他验证方式（企业 auth_type 非 email）/ 企业发件箱配置错误（SMTP 四项缺失或端口非数字）/ 发送过于频繁，请稍后再试（60 秒冷却）/ 该邮箱今日发送次数已达上限（>5）/ 请求过于频繁，请稍后再试（IP 日 >200）。
 */
@Schema(name = "EmployeeEmailVcodeFailData")
public class EmployeeEmailVcodeFailDataDoc {

	@Schema(description = "错误文案（七种）", example = "发送过于频繁，请稍后再试")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
