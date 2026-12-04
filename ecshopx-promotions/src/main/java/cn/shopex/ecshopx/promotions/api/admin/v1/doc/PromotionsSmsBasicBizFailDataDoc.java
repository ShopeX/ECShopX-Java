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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信账户信息业务失败 data（message + **status_code 403**，无 code 键）。
 * SmsBasicService 捕获 Prism ForbiddenException → ResourceException(msg, 403) 嵌入。
 */
@Schema(name = "PromotionsSmsBasicBizFailData")
public class PromotionsSmsBasicBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：登录有误,请重新登录（Prism Redis access/refresh 令牌均缺失）/"
			+ " 请重新登录（refresh 换取 access 失败/响应非法）/ 获取Prism永久令牌失败（auth.gettoken 失败）",
			example = "登录有误,请重新登录")
	public String message;

	@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
	public Integer status_code;
}
