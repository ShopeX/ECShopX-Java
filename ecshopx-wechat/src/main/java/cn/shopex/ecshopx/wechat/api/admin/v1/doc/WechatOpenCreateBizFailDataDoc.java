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
 * 仅 OpenAPI 文档；开通开放平台参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatOpenCreateBizFailData")
public class WechatOpenCreateBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT 属性非 Map/company_id 缺失或非数字）/ 未绑定公众号或小程序（appid 链均空）/ 创建开放平台账号失败（create 响应缺失/errcode!=0 且 errmsg 空/open_appid 空）/ {微信errmsg}（create errcode!=0）/ 绑定失败！（bind 响应缺失或 errcode!=0）", example = "创建开放平台账号失败")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
