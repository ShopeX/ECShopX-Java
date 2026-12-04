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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置小程序域名业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WechatWxappTemplateDomainSetBizFailData")
public class WechatWxappTemplateDomainSetBizFailDataDoc {

	@Schema(description = "错误文案：当前系统无权限（common.system-is-saas=true）/ request合法域名必填（domain 缺席或 requestdomain null/空白/字符串0）", example = "request合法域名必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
