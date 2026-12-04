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
 * 仅 OpenAPI 文档；获取企业微信配置参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * JWT 属性非 Map → UnauthorizedException「未登录」→ 真实 401（不走此形态）。
 */
@Schema(name = "WorkWechatConfigGetBizFailData")
public class WorkWechatConfigGetBizFailDataDoc {

	@Schema(description = "错误文案，固定（company_id 缺失/非数字）", example = "company_id 缺失或无效")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
