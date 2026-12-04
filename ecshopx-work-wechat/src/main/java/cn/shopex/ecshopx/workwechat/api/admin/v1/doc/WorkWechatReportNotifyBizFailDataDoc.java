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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；通讯录回调失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * **catch(Exception) 兜底把一切异常（含配置缺失/无效 ResourceException）统一改写为「error.」**（与 customer/app 回调保留原文案不同，代码原样）。
 * 签名/解密失败仍不报错（200 空体）。
 */
@Schema(name = "WorkWechatReportNotifyBizFailData")
public class WorkWechatReportNotifyBizFailDataDoc {

	@Schema(description = "错误文案，固定 error.（配置缺失/无效、事件处理异常如企微 user/get 失败・成员无手机号、其他内部异常均统一此文案）", example = "error.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
